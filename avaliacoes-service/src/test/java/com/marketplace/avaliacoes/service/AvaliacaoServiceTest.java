package com.marketplace.avaliacoes.service;

import com.marketplace.avaliacoes.client.AgendamentoClient;
import com.marketplace.avaliacoes.client.ProfissionalNotaClient;
import com.marketplace.avaliacoes.domain.Avaliacao;
import com.marketplace.avaliacoes.dto.AgendamentoDto;
import com.marketplace.avaliacoes.dto.AvaliacaoRequest;
import com.marketplace.avaliacoes.dto.AvaliacaoResponse;
import com.marketplace.avaliacoes.exception.ConflitoException;
import com.marketplace.avaliacoes.exception.RegraDeNegocioException;
import com.marketplace.avaliacoes.exception.ServicoIndisponivelException;
import com.marketplace.avaliacoes.exception.ValidacaoException;
import com.marketplace.avaliacoes.repository.AvaliacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvaliacaoServiceTest {

    @Mock
    private AvaliacaoRepository repository;

    @Mock
    private AgendamentoClient agendamentoClient;

    @Mock
    private ProfissionalNotaClient profissionalNotaClient;

    private AvaliacaoService service;

    @BeforeEach
    void setUp() {
        service = new AvaliacaoService(repository, agendamentoClient, profissionalNotaClient);
    }

    private AvaliacaoRequest requisicao() {
        return new AvaliacaoRequest(1L, 5L, 5, "Ótimo atendimento");
    }

    private AgendamentoDto agendamento(String status, Long clienteId) {
        return new AgendamentoDto(1L, clienteId, 2L, status);
    }

    private Avaliacao avaliacaoComNota(int nota) {
        Avaliacao a = new Avaliacao();
        a.setNota(nota);
        return a;
    }

    @Test
    void deveCriarAvaliacaoDeAtendimentoConcluidoESincronizarNotaMedia() {
        when(agendamentoClient.buscarPorId(1L)).thenReturn(Optional.of(agendamento("CONCLUIDO", 5L)));
        when(repository.save(any(Avaliacao.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repository.findByProfissionalId(2L)).thenReturn(List.of(avaliacaoComNota(5)));

        AvaliacaoResponse resposta = service.criar(requisicao());

        assertEquals(2L, resposta.profissionalId());
        assertEquals(5, resposta.nota());
        verify(profissionalNotaClient).atualizarNotaMedia(2L, new BigDecimal("5.00"), 1);
    }

    @Test
    void deveRejeitarAvaliacaoQuandoAgendamentoNaoEstiverConcluido() {
        when(agendamentoClient.buscarPorId(1L)).thenReturn(Optional.of(agendamento("SOLICITADO", 5L)));

        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.criar(requisicao()));

        assertTrue(ex.getMessage().toLowerCase().contains("concluído"));
        verify(repository, never()).save(any());
    }

    @Test
    void deveRejeitarAvaliacaoFeitaPorOutroCliente() {
        when(agendamentoClient.buscarPorId(1L)).thenReturn(Optional.of(agendamento("CONCLUIDO", 77L)));

        assertThrows(RegraDeNegocioException.class, () -> service.criar(requisicao()));

        verify(repository, never()).save(any());
    }

    @Test
    void deveRejeitarAvaliacaoDuplicadaDoMesmoAgendamento() {
        when(agendamentoClient.buscarPorId(1L)).thenReturn(Optional.of(agendamento("CONCLUIDO", 5L)));
        when(repository.existsByAgendamentoId(1L)).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service.criar(requisicao()));

        verify(repository, never()).save(any());
    }

    @Test
    void deveRejeitarAvaliacaoQuandoAgendamentoNaoExistir() {
        when(agendamentoClient.buscarPorId(1L)).thenReturn(Optional.empty());

        assertThrows(RegraDeNegocioException.class, () -> service.criar(requisicao()));

        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 6})
    void deveRejeitarNotaForaDoIntervaloDeUmACinco(int notaInvalida) {
        AvaliacaoRequest req = new AvaliacaoRequest(1L, 5L, notaInvalida, null);

        assertThrows(ValidacaoException.class, () -> service.criar(req));

        verifyNoInteractions(agendamentoClient, repository);
    }

    @Test
    void devePropagarErroENaoGravarQuandoServicoDeAgendamentosEstiverIndisponivel() {
        when(agendamentoClient.buscarPorId(1L)).thenThrow(new ServicoIndisponivelException("fora do ar"));

        assertThrows(ServicoIndisponivelException.class, () -> service.criar(requisicao()));

        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveDesfazerAvaliacaoQuandoSincronizacaoDaNotaMediaFalhar() {
        when(agendamentoClient.buscarPorId(1L)).thenReturn(Optional.of(agendamento("CONCLUIDO", 5L)));
        when(repository.save(any(Avaliacao.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repository.findByProfissionalId(2L)).thenReturn(List.of(avaliacaoComNota(5)));
        doThrow(new ServicoIndisponivelException("fora do ar"))
                .when(profissionalNotaClient).atualizarNotaMedia(any(), any(), anyInt());

        AvaliacaoResponse resposta = service.criar(requisicao());

        assertEquals(5, resposta.nota());
        verify(repository).save(any(Avaliacao.class));
    }

    @Test
    void deveCalcularMediaComDuasCasasDecimais() {
        BigDecimal media = AvaliacaoService.calcularMedia(
                List.of(avaliacaoComNota(5), avaliacaoComNota(4), avaliacaoComNota(4)));

        assertEquals(new BigDecimal("4.33"), media);
    }

    @Test
    void deveRetornarMediaZeroQuandoNaoHouverAvaliacoes() {
        assertEquals(new BigDecimal("0.00"), AvaliacaoService.calcularMedia(List.of()));
    }
}

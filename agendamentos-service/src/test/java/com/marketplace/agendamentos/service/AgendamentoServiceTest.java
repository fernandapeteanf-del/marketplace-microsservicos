package com.marketplace.agendamentos.service;

import com.marketplace.agendamentos.client.ProfissionalClient;
import com.marketplace.agendamentos.domain.Agendamento;
import com.marketplace.agendamentos.domain.StatusAgendamento;
import com.marketplace.agendamentos.dto.AgendamentoRequest;
import com.marketplace.agendamentos.dto.AgendamentoResponse;
import com.marketplace.agendamentos.dto.ProfissionalDto;
import com.marketplace.agendamentos.exception.ConflitoException;
import com.marketplace.agendamentos.exception.RegraDeNegocioException;
import com.marketplace.agendamentos.exception.ServicoIndisponivelException;
import com.marketplace.agendamentos.repository.AgendamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2030, 1, 10, 9, 0);

    @Mock
    private AgendamentoRepository repository;

    @Mock
    private ProfissionalClient profissionalClient;

    private AgendamentoService service;

    @BeforeEach
    void setUp() {
        ZoneId zona = ZoneId.systemDefault();
        Clock relogioFixo = Clock.fixed(AGORA.atZone(zona).toInstant(), zona);
        service = new AgendamentoService(repository, profissionalClient, relogioFixo);
    }

    private AgendamentoRequest requisicao() {
        return new AgendamentoRequest(2L, 1L, AGORA.plusDays(1), null, "Trocar tomadas");
    }

    private ProfissionalDto profissionalAtivo() {
        return new ProfissionalDto(1L, "Carlos Silva", new BigDecimal("120.00"), true);
    }

    private Agendamento agendamentoComStatus(StatusAgendamento status) {
        Agendamento a = new Agendamento();
        a.setProfissionalId(1L);
        a.setClienteId(2L);
        a.setStatus(status);
        return a;
    }

    @Test
    void deveCriarAgendamentoSolicitadoUsandoPrecoDoProfissionalQuandoValorNaoInformado() {
        when(profissionalClient.buscarPorId(1L)).thenReturn(Optional.of(profissionalAtivo()));
        when(repository.save(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));

        AgendamentoResponse resposta = service.criar(requisicao());

        assertEquals(StatusAgendamento.SOLICITADO, resposta.status());
        assertEquals(new BigDecimal("120.00"), resposta.valor());
        ArgumentCaptor<Agendamento> captor = ArgumentCaptor.forClass(Agendamento.class);
        verify(repository).save(captor.capture());
        assertEquals(1L, captor.getValue().getProfissionalId());
        assertEquals(2L, captor.getValue().getClienteId());
    }

    @Test
    void deveRejeitarAgendamentoQuandoProfissionalNaoExistir() {
        when(profissionalClient.buscarPorId(1L)).thenReturn(Optional.empty());

        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.criar(requisicao()));

        assertTrue(ex.getMessage().contains("não encontrado"));
        verify(repository, never()).save(any());
    }

    @Test
    void deveRejeitarAgendamentoQuandoHorarioJaEstiverOcupado() {
        AgendamentoRequest req = requisicao();
        when(profissionalClient.buscarPorId(1L)).thenReturn(Optional.of(profissionalAtivo()));
        when(repository.existsByProfissionalIdAndDataHoraAndStatusNot(
                eq(1L), eq(req.dataHora()), eq(StatusAgendamento.CANCELADO))).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service.criar(req));

        verify(repository, never()).save(any());
    }

    @Test
    void devePropagarErroENaoGravarQuandoServicoDeProfissionaisEstiverIndisponivel() {
        when(profissionalClient.buscarPorId(1L)).thenThrow(new ServicoIndisponivelException("fora do ar"));

        assertThrows(ServicoIndisponivelException.class, () -> service.criar(requisicao()));

        verifyNoInteractions(repository);
    }

    @Test
    void deveImpedirCancelamentoDeAgendamentoJaConcluido() {
        when(repository.findById(10L)).thenReturn(Optional.of(agendamentoComStatus(StatusAgendamento.CONCLUIDO)));

        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.cancelar(10L));

        assertTrue(ex.getMessage().contains("concluído"));
        verify(repository, never()).save(any());
    }

    @Test
    void deveAtualizarStatusDeSolicitadoParaConfirmado() {
        Agendamento existente = agendamentoComStatus(StatusAgendamento.SOLICITADO);
        when(repository.findById(10L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));

        AgendamentoResponse resposta = service.atualizarStatus(10L, StatusAgendamento.CONFIRMADO);

        assertEquals(StatusAgendamento.CONFIRMADO, resposta.status());
        verify(repository).save(existente);
    }

    @Test
    void deveRejeitarTransicaoInvalidaDeStatus() {
        when(repository.findById(10L)).thenReturn(Optional.of(agendamentoComStatus(StatusAgendamento.CANCELADO)));

        assertThrows(RegraDeNegocioException.class,
                () -> service.atualizarStatus(10L, StatusAgendamento.CONFIRMADO));

        verify(repository, never()).save(any());
    }
}

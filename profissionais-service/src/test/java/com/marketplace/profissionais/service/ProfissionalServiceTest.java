package com.marketplace.profissionais.service;

import com.marketplace.profissionais.domain.Profissional;
import com.marketplace.profissionais.dto.BuscaFiltro;
import com.marketplace.profissionais.dto.NotaMediaRequest;
import com.marketplace.profissionais.dto.ProfissionalRequest;
import com.marketplace.profissionais.dto.ProfissionalResponse;
import com.marketplace.profissionais.exception.ConflitoException;
import com.marketplace.profissionais.exception.NaoEncontradoException;
import com.marketplace.profissionais.exception.RegraDeNegocioException;
import com.marketplace.profissionais.exception.ValidacaoException;
import com.marketplace.profissionais.repository.ProfissionalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfissionalServiceTest {

    @Mock
    private ProfissionalRepository repository;

    @InjectMocks
    private ProfissionalService service;

    private Profissional profissional(Long usuarioId, String nome, Double lat, Double lng) {
        Profissional p = new Profissional();
        p.setUsuarioId(usuarioId);
        p.atualizarDados(nome, Set.of("Eletricista"), new BigDecimal("100"), "São Paulo", lat, lng, true);
        return p;
    }

    private ProfissionalRequest requisicaoValida(Long usuarioId) {
        return new ProfissionalRequest(usuarioId, " Carlos Silva ", Set.of("Eletricista", " eletricista "),
                new BigDecimal("120"), "São Paulo", -23.5505, -46.6333, null);
    }

    @Test
    void deveCriarProfissionalNormalizandoDadosEAtivandoPorPadrao() {
        when(repository.save(any(Profissional.class))).thenAnswer(inv -> inv.getArgument(0));

        ProfissionalResponse resposta = service.criar(requisicaoValida(10L));

        assertEquals("Carlos Silva", resposta.nome());
        assertEquals(1, resposta.especialidades().size());
        assertEquals(new BigDecimal("120.00"), resposta.precoMedio());
        assertEquals(new BigDecimal("0.00"), resposta.notaMedia());
        assertTrue(resposta.ativo());
        verify(repository).save(any(Profissional.class));
    }

    @Test
    void deveRejeitarSegundoPerfilParaOMesmoUsuario() {
        when(repository.existsByUsuarioId(10L)).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service.criar(requisicaoValida(10L)));

        verify(repository, never()).save(any());
    }

    @Test
    void deveRejeitarCadastroComApenasUmaCoordenada() {
        ProfissionalRequest req = new ProfissionalRequest(10L, "Carlos", Set.of("Eletricista"),
                new BigDecimal("120"), "São Paulo", -23.5505, null, null);

        assertThrows(ValidacaoException.class, () -> service.criar(req));

        verifyNoInteractions(repository);
    }

    @Test
    void deveLancarNaoEncontradoQuandoProfissionalNaoExistir() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveAtualizarNotaMediaETotalDeAvaliacoes() {
        Profissional existente = profissional(10L, "Carlos", null, null);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Profissional.class))).thenAnswer(inv -> inv.getArgument(0));

        ProfissionalResponse resposta = service.atualizarNotaMedia(1L,
                new NotaMediaRequest(new BigDecimal("4.5"), 12));

        assertEquals(new BigDecimal("4.50"), resposta.notaMedia());
        assertEquals(12, resposta.totalAvaliacoes());
    }

    @Test
    void deveRejeitarNotaMediaMaiorQueCinco() {
        Profissional existente = profissional(10L, "Carlos", null, null);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        assertThrows(ValidacaoException.class, () -> service.atualizarNotaMedia(1L,
                new NotaMediaRequest(new BigDecimal("5.5"), 1)));

        verify(repository, never()).save(any());
    }

    @Test
    void deveImpedirTrocaDoUsuarioDonoDoPerfil() {
        Profissional existente = profissional(10L, "Carlos", null, null);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        assertThrows(RegraDeNegocioException.class, () -> service.atualizar(1L, requisicaoValida(99L)));

        verify(repository, never()).save(any());
    }

    @Test
    void deveOrdenarBuscaPorDistanciaEAplicarRaioEEspecialidade() {
        Profissional longe = profissional(1L, "Longe", -22.9099, -47.0626);   // ~85 km da origem
        Profissional perto = profissional(2L, "Perto", -23.5600, -46.6500);   // ~2 km da origem
        when(repository.findAll(ArgumentMatchers.<Specification<Profissional>>any()))
                .thenReturn(List.of(longe, perto));

        List<ProfissionalResponse> ordenados = service.buscar(
                new BuscaFiltro(null, "eletricista", null, null, -23.5505, -46.6333, null));
        List<ProfissionalResponse> noRaio = service.buscar(
                new BuscaFiltro(null, null, null, null, -23.5505, -46.6333, 10.0));
        List<ProfissionalResponse> outraEspecialidade = service.buscar(
                new BuscaFiltro(null, "encanador", null, null, null, null, null));

        assertEquals(List.of("Perto", "Longe"), ordenados.stream().map(ProfissionalResponse::nome).toList());
        assertNotNull(ordenados.get(0).distanciaKm());
        assertTrue(ordenados.get(0).distanciaKm() < ordenados.get(1).distanciaKm());
        assertEquals(List.of("Perto"), noRaio.stream().map(ProfissionalResponse::nome).toList());
        assertTrue(outraEspecialidade.isEmpty());
    }

    @Test
    void deveRejeitarRaioSemPontoDeOrigem() {
        assertThrows(ValidacaoException.class,
                () -> service.buscar(new BuscaFiltro(null, null, null, null, null, null, 5.0)));

        verifyNoInteractions(repository);
    }
}

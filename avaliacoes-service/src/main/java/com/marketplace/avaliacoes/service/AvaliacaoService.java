package com.marketplace.avaliacoes.service;

import com.marketplace.avaliacoes.client.AgendamentoClient;
import com.marketplace.avaliacoes.client.ProfissionalNotaClient;
import com.marketplace.avaliacoes.domain.Avaliacao;
import com.marketplace.avaliacoes.dto.AgendamentoDto;
import com.marketplace.avaliacoes.dto.AvaliacaoRequest;
import com.marketplace.avaliacoes.dto.AvaliacaoResponse;
import com.marketplace.avaliacoes.dto.MediaResponse;
import com.marketplace.avaliacoes.exception.ConflitoException;
import com.marketplace.avaliacoes.exception.RegraDeNegocioException;
import com.marketplace.avaliacoes.exception.ServicoIndisponivelException;
import com.marketplace.avaliacoes.exception.ValidacaoException;
import com.marketplace.avaliacoes.repository.AvaliacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class AvaliacaoService {

    private static final Logger log = LoggerFactory.getLogger(AvaliacaoService.class);
    private static final String STATUS_CONCLUIDO = "CONCLUIDO";

    private final AvaliacaoRepository repository;
    private final AgendamentoClient agendamentoClient;
    private final ProfissionalNotaClient profissionalNotaClient;

    public AvaliacaoService(AvaliacaoRepository repository, AgendamentoClient agendamentoClient,
                            ProfissionalNotaClient profissionalNotaClient) {
        this.repository = repository;
        this.agendamentoClient = agendamentoClient;
        this.profissionalNotaClient = profissionalNotaClient;
    }

    /**
     * Regras: nota de 1 a 5; o agendamento deve existir (consulta REST ao serviço de Agendamentos),
     * estar CONCLUIDO e pertencer ao cliente que avalia; um agendamento só pode ser avaliado uma vez.
     * Se Agendamentos estiver fora do ar, lança ServicoIndisponivelException e nada é gravado.
     * Depois de gravar, tenta sincronizar a nota média em Profissionais; falha nessa etapa é
     * apenas registrada em log e não desfaz a avaliação.
     */
    public AvaliacaoResponse criar(AvaliacaoRequest req) {
        validarNota(req.nota());

        AgendamentoDto agendamento = agendamentoClient.buscarPorId(req.agendamentoId())
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Agendamento " + req.agendamentoId() + " não encontrado"));
        if (!STATUS_CONCLUIDO.equals(agendamento.status())) {
            throw new RegraDeNegocioException("Só é possível avaliar atendimentos concluídos");
        }
        if (!agendamento.clienteId().equals(req.clienteId())) {
            throw new RegraDeNegocioException("Apenas o cliente do agendamento pode avaliá-lo");
        }
        if (repository.existsByAgendamentoId(req.agendamentoId())) {
            throw new ConflitoException("Este agendamento já foi avaliado");
        }

        Avaliacao a = new Avaliacao();
        a.setAgendamentoId(req.agendamentoId());
        a.setProfissionalId(agendamento.profissionalId());
        a.setClienteId(req.clienteId());
        a.setNota(req.nota());
        a.setComentario(req.comentario() == null || req.comentario().isBlank() ? null : req.comentario().trim());
        Avaliacao salva = repository.save(a);

        sincronizarNotaMedia(salva.getProfissionalId());
        return AvaliacaoResponse.from(salva);
    }

    @Transactional(readOnly = true)
    public MediaResponse media(Long profissionalId) {
        List<Avaliacao> avaliacoes = repository.findByProfissionalId(profissionalId);
        return new MediaResponse(profissionalId, calcularMedia(avaliacoes), avaliacoes.size());
    }

    private void sincronizarNotaMedia(Long profissionalId) {
        try {
            MediaResponse m = media(profissionalId);
            profissionalNotaClient.atualizarNotaMedia(profissionalId, m.notaMedia(), m.totalAvaliacoes());
        } catch (ServicoIndisponivelException e) {
            log.warn("Avaliação gravada, mas não foi possível sincronizar a nota média do profissional {}: {}",
                    profissionalId, e.getMessage());
        }
    }

    /** Regra: a nota deve estar entre 1 e 5. */
    static void validarNota(Integer nota) {
        if (nota == null || nota < 1 || nota > 5) {
            throw new ValidacaoException("A nota deve estar entre 1 e 5");
        }
    }

    /** Média aritmética com 2 casas decimais; sem avaliações, retorna 0.00. */
    static BigDecimal calcularMedia(List<Avaliacao> avaliacoes) {
        if (avaliacoes.isEmpty()) {
            return BigDecimal.ZERO.setScale(2);
        }
        long soma = avaliacoes.stream().mapToLong(Avaliacao::getNota).sum();
        return BigDecimal.valueOf(soma)
                .divide(BigDecimal.valueOf(avaliacoes.size()), 2, RoundingMode.HALF_UP);
    }
}

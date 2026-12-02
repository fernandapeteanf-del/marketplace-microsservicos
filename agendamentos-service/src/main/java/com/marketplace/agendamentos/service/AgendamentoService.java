package com.marketplace.agendamentos.service;

import com.marketplace.agendamentos.client.ProfissionalClient;
import com.marketplace.agendamentos.domain.Agendamento;
import com.marketplace.agendamentos.domain.StatusAgendamento;
import com.marketplace.agendamentos.dto.AgendamentoRequest;
import com.marketplace.agendamentos.dto.AgendamentoResponse;
import com.marketplace.agendamentos.dto.ProfissionalDto;
import com.marketplace.agendamentos.exception.ConflitoException;
import com.marketplace.agendamentos.exception.NaoEncontradoException;
import com.marketplace.agendamentos.exception.RegraDeNegocioException;
import com.marketplace.agendamentos.exception.ValidacaoException;
import com.marketplace.agendamentos.repository.AgendamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;
    private final ProfissionalClient profissionalClient;
    private final Clock clock;

    public AgendamentoService(AgendamentoRepository repository, ProfissionalClient profissionalClient, Clock clock) {
        this.repository = repository;
        this.profissionalClient = profissionalClient;
        this.clock = clock;
    }

    /**
     * Regras: data/hora no futuro; profissional deve existir e estar ativo (consulta REST ao serviço de
     * Profissionais; se ele estiver fora do ar, lança ServicoIndisponivelException e nada é gravado);
     * o profissional não pode ter outro agendamento não cancelado no mesmo horário.
     * Sem HTTP dentro de transação: a chamada remota acontece antes de abrir a transação do save.
     */
    public AgendamentoResponse criar(AgendamentoRequest req) {
        if (!req.dataHora().isAfter(LocalDateTime.now(clock))) {
            throw new ValidacaoException("A data e hora do agendamento devem estar no futuro");
        }

        ProfissionalDto profissional = profissionalClient.buscarPorId(req.profissionalId())
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Profissional " + req.profissionalId() + " não encontrado"));
        if (!profissional.ativo()) {
            throw new RegraDeNegocioException("Profissional " + req.profissionalId() + " não está ativo");
        }

        if (repository.existsByProfissionalIdAndDataHoraAndStatusNot(
                req.profissionalId(), req.dataHora(), StatusAgendamento.CANCELADO)) {
            throw new ConflitoException("O profissional já possui um agendamento neste horário");
        }

        BigDecimal valor = req.valor() != null ? req.valor() : profissional.precoMedio();
        if (valor == null || valor.signum() <= 0) {
            throw new ValidacaoException("Informe um valor maior que zero para o serviço");
        }

        Agendamento a = new Agendamento();
        a.setClienteId(req.clienteId());
        a.setProfissionalId(req.profissionalId());
        a.setDataHora(req.dataHora());
        a.setValor(valor.setScale(2, RoundingMode.HALF_UP));
        a.setDescricao(req.descricao());
        a.setStatus(StatusAgendamento.SOLICITADO);
        return AgendamentoResponse.from(repository.save(a));
    }

    @Transactional(readOnly = true)
    public AgendamentoResponse buscarPorId(Long id) {
        return AgendamentoResponse.from(obter(id));
    }

    /** Regra: só são aceitas as transições definidas em StatusAgendamento.podeTransitarPara. */
    @Transactional
    public AgendamentoResponse atualizarStatus(Long id, StatusAgendamento novoStatus) {
        Agendamento a = obter(id);
        if (!a.getStatus().podeTransitarPara(novoStatus)) {
            throw new RegraDeNegocioException(
                    "Transição de status não permitida: " + a.getStatus() + " -> " + novoStatus);
        }
        a.setStatus(novoStatus);
        return AgendamentoResponse.from(repository.save(a));
    }

    /** Regra: serviço concluído não pode ser cancelado. Cancelar duas vezes é idempotente. */
    @Transactional
    public void cancelar(Long id) {
        Agendamento a = obter(id);
        if (a.getStatus() == StatusAgendamento.CANCELADO) {
            return;
        }
        if (a.getStatus() == StatusAgendamento.CONCLUIDO) {
            throw new RegraDeNegocioException("Não é possível cancelar um serviço já concluído");
        }
        a.setStatus(StatusAgendamento.CANCELADO);
        repository.save(a);
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponse> historicoDoProfissional(Long profissionalId) {
        return repository.findByProfissionalIdOrderByDataHoraDesc(profissionalId).stream()
                .map(AgendamentoResponse::from)
                .toList();
    }

    private Agendamento obter(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Agendamento " + id + " não encontrado"));
    }
}

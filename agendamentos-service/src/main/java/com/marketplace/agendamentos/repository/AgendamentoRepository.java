package com.marketplace.agendamentos.repository;

import com.marketplace.agendamentos.domain.Agendamento;
import com.marketplace.agendamentos.domain.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    /** Base da regra "rejeitar horário ocupado": existe agendamento do profissional no mesmo horário que não esteja cancelado? */
    boolean existsByProfissionalIdAndDataHoraAndStatusNot(Long profissionalId, LocalDateTime dataHora,
                                                          StatusAgendamento status);

    /** Histórico do profissional (GET /profissionais/{id}/historico). */
    List<Agendamento> findByProfissionalIdOrderByDataHoraDesc(Long profissionalId);
}

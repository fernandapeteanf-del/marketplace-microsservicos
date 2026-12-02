package com.marketplace.agendamentos.dto;

import com.marketplace.agendamentos.domain.Agendamento;
import com.marketplace.agendamentos.domain.StatusAgendamento;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public record AgendamentoResponse(
        Long id,
        Long clienteId,
        Long profissionalId,
        LocalDateTime dataHora,
        BigDecimal valor,
        String descricao,
        StatusAgendamento status,
        Instant criadoEm) {

    public static AgendamentoResponse from(Agendamento a) {
        return new AgendamentoResponse(a.getId(), a.getClienteId(), a.getProfissionalId(), a.getDataHora(),
                a.getValor(), a.getDescricao(), a.getStatus(), a.getCriadoEm());
    }
}

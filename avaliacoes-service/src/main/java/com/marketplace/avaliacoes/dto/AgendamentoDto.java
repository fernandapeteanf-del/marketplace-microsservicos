package com.marketplace.avaliacoes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Visão mínima do agendamento, lida da resposta de GET /agendamentos/{id}. Campos extras são ignorados. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AgendamentoDto(Long id, Long clienteId, Long profissionalId, String status) {
}

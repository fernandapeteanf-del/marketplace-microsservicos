package com.marketplace.agendamentos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Visão mínima do profissional, lida da resposta de GET /profissionais/{id}. Campos extras são ignorados. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProfissionalDto(Long id, String nome, BigDecimal precoMedio, boolean ativo) {
}

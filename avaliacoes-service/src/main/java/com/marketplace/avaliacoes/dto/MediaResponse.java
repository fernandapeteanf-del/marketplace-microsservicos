package com.marketplace.avaliacoes.dto;

import java.math.BigDecimal;

public record MediaResponse(Long profissionalId, BigDecimal notaMedia, int totalAvaliacoes) {
}

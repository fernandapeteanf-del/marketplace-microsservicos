package com.marketplace.profissionais.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Usado pelo serviço de Avaliações para sincronizar a cópia da nota média. */
public record NotaMediaRequest(
        @NotNull(message = "é obrigatória") @DecimalMin(value = "0.0", message = "deve estar entre 0 e 5") @DecimalMax(value = "5.0", message = "deve estar entre 0 e 5") BigDecimal notaMedia,
        @NotNull(message = "é obrigatório") @PositiveOrZero(message = "não pode ser negativo") Integer totalAvaliacoes) {
}

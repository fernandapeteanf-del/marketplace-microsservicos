package com.marketplace.agendamentos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Se o valor não for informado, é usado o preço médio do profissional. */
public record AgendamentoRequest(
        @NotNull(message = "é obrigatório") Long clienteId,
        @NotNull(message = "é obrigatório") Long profissionalId,
        @NotNull(message = "é obrigatória") LocalDateTime dataHora,
        @DecimalMin(value = "0.01", message = "deve ser maior que zero") BigDecimal valor,
        @Size(max = 500, message = "máximo de 500 caracteres") String descricao) {
}

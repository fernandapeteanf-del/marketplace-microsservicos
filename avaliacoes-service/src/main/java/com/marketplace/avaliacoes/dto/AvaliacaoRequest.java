package com.marketplace.avaliacoes.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AvaliacaoRequest(
        @NotNull(message = "é obrigatório") Long agendamentoId,
        @NotNull(message = "é obrigatório") Long clienteId,
        @NotNull(message = "é obrigatória") @Min(value = 1, message = "deve estar entre 1 e 5") @Max(value = 5, message = "deve estar entre 1 e 5") Integer nota,
        @Size(max = 1000, message = "máximo de 1000 caracteres") String comentario) {
}

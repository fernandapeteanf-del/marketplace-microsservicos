package com.marketplace.profissionais.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

public record ProfissionalRequest(
        @NotNull(message = "é obrigatório") Long usuarioId,
        @NotBlank(message = "é obrigatório") @Size(max = 120, message = "máximo de 120 caracteres") String nome,
        @NotEmpty(message = "informe ao menos uma especialidade") Set<@NotBlank(message = "não pode ser vazia") @Size(max = 60, message = "máximo de 60 caracteres") String> especialidades,
        @NotNull(message = "é obrigatório") @DecimalMin(value = "0.01", message = "deve ser maior que zero") BigDecimal precoMedio,
        @NotBlank(message = "é obrigatória") @Size(max = 80, message = "máximo de 80 caracteres") String cidade,
        @DecimalMin(value = "-90", message = "deve estar entre -90 e 90") @DecimalMax(value = "90", message = "deve estar entre -90 e 90") Double latitude,
        @DecimalMin(value = "-180", message = "deve estar entre -180 e 180") @DecimalMax(value = "180", message = "deve estar entre -180 e 180") Double longitude,
        Boolean ativo) {
}

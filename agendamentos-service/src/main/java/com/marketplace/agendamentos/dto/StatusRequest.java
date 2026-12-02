package com.marketplace.agendamentos.dto;

import com.marketplace.agendamentos.domain.StatusAgendamento;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "é obrigatório") StatusAgendamento status) {
}

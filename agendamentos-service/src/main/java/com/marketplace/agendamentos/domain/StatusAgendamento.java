package com.marketplace.agendamentos.domain;

public enum StatusAgendamento {
    SOLICITADO,
    CONFIRMADO,
    CONCLUIDO,
    CANCELADO;

    /**
     * Fluxo permitido: SOLICITADO -> CONFIRMADO -> CONCLUIDO, e cancelamento a partir de
     * SOLICITADO ou CONFIRMADO. CONCLUIDO e CANCELADO são estados finais.
     */
    public boolean podeTransitarPara(StatusAgendamento destino) {
        return switch (this) {
            case SOLICITADO -> destino == CONFIRMADO || destino == CANCELADO;
            case CONFIRMADO -> destino == CONCLUIDO || destino == CANCELADO;
            case CONCLUIDO, CANCELADO -> false;
        };
    }
}

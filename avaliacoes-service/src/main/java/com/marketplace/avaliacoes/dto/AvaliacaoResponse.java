package com.marketplace.avaliacoes.dto;

import com.marketplace.avaliacoes.domain.Avaliacao;

import java.time.Instant;

public record AvaliacaoResponse(
        Long id,
        Long agendamentoId,
        Long profissionalId,
        Long clienteId,
        int nota,
        String comentario,
        Instant criadoEm) {

    public static AvaliacaoResponse from(Avaliacao a) {
        return new AvaliacaoResponse(a.getId(), a.getAgendamentoId(), a.getProfissionalId(), a.getClienteId(),
                a.getNota(), a.getComentario(), a.getCriadoEm());
    }
}

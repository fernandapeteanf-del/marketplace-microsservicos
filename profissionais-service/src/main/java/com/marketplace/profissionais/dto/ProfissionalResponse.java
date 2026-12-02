package com.marketplace.profissionais.dto;

import com.marketplace.profissionais.domain.Profissional;

import java.math.BigDecimal;
import java.util.Set;
import java.util.TreeSet;

public record ProfissionalResponse(
        Long id,
        Long usuarioId,
        String nome,
        Set<String> especialidades,
        BigDecimal precoMedio,
        String cidade,
        Double latitude,
        Double longitude,
        BigDecimal notaMedia,
        int totalAvaliacoes,
        boolean ativo,
        Double distanciaKm) {

    public static ProfissionalResponse from(Profissional p, Double distanciaKm) {
        return new ProfissionalResponse(
                p.getId(), p.getUsuarioId(), p.getNome(), new TreeSet<>(p.getEspecialidades()),
                p.getPrecoMedio(), p.getCidade(), p.getLatitude(), p.getLongitude(),
                p.getNotaMedia(), p.getTotalAvaliacoes(), p.isAtivo(), distanciaKm);
    }
}

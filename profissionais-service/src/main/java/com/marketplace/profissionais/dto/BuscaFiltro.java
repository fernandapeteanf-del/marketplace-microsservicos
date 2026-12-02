package com.marketplace.profissionais.dto;

import java.math.BigDecimal;

/** Filtros da busca. Todos opcionais. lat/lng definem o ponto de origem para o cálculo de distância. */
public record BuscaFiltro(String cidade, String especialidade, BigDecimal precoMax, BigDecimal notaMin,
                          Double lat, Double lng, Double raioKm) {
}

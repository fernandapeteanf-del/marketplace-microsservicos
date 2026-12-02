package com.marketplace.profissionais.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DistanciaCalculatorTest {

    @Test
    void deveCalcularDistanciaAproximadaEntreSaoPauloERioDeJaneiro() {
        double km = DistanciaCalculator.haversineKm(-23.5505, -46.6333, -22.9068, -43.1729);

        assertEquals(360.0, km, 10.0);
    }

    @Test
    void deveRetornarZeroParaOMesmoPonto() {
        assertEquals(0.0, DistanciaCalculator.haversineKm(-23.5505, -46.6333, -23.5505, -46.6333));
    }
}

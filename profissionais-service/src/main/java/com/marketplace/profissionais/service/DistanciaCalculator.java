package com.marketplace.profissionais.service;

/** Cálculo de distância entre dois pontos (fórmula de Haversine). */
public final class DistanciaCalculator {

    private static final double RAIO_TERRA_KM = 6371.0088;

    private DistanciaCalculator() {
    }

    /** @return distância em km, arredondada para 2 casas decimais */
    public static double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(RAIO_TERRA_KM * c * 100.0) / 100.0;
    }
}

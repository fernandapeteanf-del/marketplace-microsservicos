package com.marketplace.avaliacoes.client;

import com.marketplace.avaliacoes.exception.ServicoIndisponivelException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Map;

/** Chama PATCH {profissionais.base-url}/profissionais/{id}/nota-media. */
@Component
public class ProfissionalNotaRestClient implements ProfissionalNotaClient {

    private final RestClient restClient;

    public ProfissionalNotaRestClient(@Qualifier("profissionaisRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public void atualizarNotaMedia(Long profissionalId, BigDecimal notaMedia, int totalAvaliacoes) {
        try {
            restClient.patch()
                    .uri("/profissionais/{id}/nota-media", profissionalId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("notaMedia", notaMedia, "totalAvaliacoes", totalAvaliacoes))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new ServicoIndisponivelException("Serviço de Profissionais indisponível no momento", e);
        }
    }
}

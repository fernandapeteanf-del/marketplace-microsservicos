package com.marketplace.agendamentos.client;

import com.marketplace.agendamentos.dto.ProfissionalDto;
import com.marketplace.agendamentos.exception.ServicoIndisponivelException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/** Chama GET {profissionais.base-url}/profissionais/{id}. */
@Component
public class ProfissionalRestClient implements ProfissionalClient {

    private final RestClient restClient;

    public ProfissionalRestClient(@Qualifier("profissionaisRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Optional<ProfissionalDto> buscarPorId(Long id) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/profissionais/{id}", id)
                    .retrieve()
                    .body(ProfissionalDto.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new ServicoIndisponivelException("Serviço de Profissionais indisponível no momento", e);
        }
    }
}

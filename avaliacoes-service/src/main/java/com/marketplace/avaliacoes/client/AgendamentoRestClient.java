package com.marketplace.avaliacoes.client;

import com.marketplace.avaliacoes.dto.AgendamentoDto;
import com.marketplace.avaliacoes.exception.ServicoIndisponivelException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/** Chama GET {agendamentos.base-url}/agendamentos/{id}. */
@Component
public class AgendamentoRestClient implements AgendamentoClient {

    private final RestClient restClient;

    public AgendamentoRestClient(@Qualifier("agendamentosRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Optional<AgendamentoDto> buscarPorId(Long id) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/agendamentos/{id}", id)
                    .retrieve()
                    .body(AgendamentoDto.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new ServicoIndisponivelException("Serviço de Agendamentos indisponível no momento", e);
        }
    }
}

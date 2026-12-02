package com.marketplace.avaliacoes.client;

import com.marketplace.avaliacoes.dto.AgendamentoDto;

import java.util.Optional;

/** Porta de saída para o serviço de Agendamentos (facilita simular a dependência nos testes unitários). */
public interface AgendamentoClient {

    /**
     * @return o agendamento, ou vazio se o serviço responder 404
     * @throws com.marketplace.avaliacoes.exception.ServicoIndisponivelException se o serviço estiver fora do ar,
     *         estourar o tempo limite ou responder com erro
     */
    Optional<AgendamentoDto> buscarPorId(Long id);
}

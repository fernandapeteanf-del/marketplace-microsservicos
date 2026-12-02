package com.marketplace.agendamentos.client;

import com.marketplace.agendamentos.dto.ProfissionalDto;

import java.util.Optional;

/** Porta de saída para o serviço de Profissionais (facilita simular a dependência nos testes unitários). */
public interface ProfissionalClient {

    /**
     * @return o profissional, ou vazio se o serviço responder 404
     * @throws com.marketplace.agendamentos.exception.ServicoIndisponivelException se o serviço estiver fora do ar,
     *         estourar o tempo limite ou responder com erro
     */
    Optional<ProfissionalDto> buscarPorId(Long id);
}

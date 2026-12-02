package com.marketplace.avaliacoes.client;

import java.math.BigDecimal;

/** Porta de saída para sincronizar a cópia da nota média no serviço de Profissionais. */
public interface ProfissionalNotaClient {

    /** @throws com.marketplace.avaliacoes.exception.ServicoIndisponivelException em caso de falha de comunicação */
    void atualizarNotaMedia(Long profissionalId, BigDecimal notaMedia, int totalAvaliacoes);
}

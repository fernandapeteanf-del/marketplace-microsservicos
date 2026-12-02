package com.marketplace.agendamentos.exception;

/** Falha de comunicação com outro microsserviço: fora do ar, timeout ou resposta de erro (HTTP 503). */
public class ServicoIndisponivelException extends RuntimeException {
    public ServicoIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public ServicoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}

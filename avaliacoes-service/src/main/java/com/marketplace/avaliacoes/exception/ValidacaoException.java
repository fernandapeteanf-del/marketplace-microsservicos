package com.marketplace.avaliacoes.exception;

/** Dados de entrada inválidos detectados nas regras do serviço (HTTP 400). */
public class ValidacaoException extends RuntimeException {
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}

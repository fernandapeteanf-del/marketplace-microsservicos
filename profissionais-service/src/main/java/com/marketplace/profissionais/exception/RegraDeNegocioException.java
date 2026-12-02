package com.marketplace.profissionais.exception;

/** Operação bem formada, mas proibida por uma regra de negócio (HTTP 422). */
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}

package com.example.cadastro.exception;

/**
 * Usada para violação de regras de negócio (ex.: contatos principais inválidos).
 */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}

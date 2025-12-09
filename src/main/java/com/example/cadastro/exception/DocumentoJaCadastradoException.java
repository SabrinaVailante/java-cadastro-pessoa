package com.example.cadastro.exception;

/**
 * Lançada quando um CPF/documento já existe no cadastro.
 */
public class DocumentoJaCadastradoException extends RuntimeException {

    public DocumentoJaCadastradoException(String documento) {
        super("Documento já cadastrado: " + documento);
    }
}


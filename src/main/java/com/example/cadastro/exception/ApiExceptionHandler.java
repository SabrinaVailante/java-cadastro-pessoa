package com.example.cadastro.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centraliza o tratamento de erros da API.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    // 400 - Erros de validação (Bean Validation: @NotBlank, @Pattern, etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {

        List<Map<String, String>> erros = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> {
                    String campo;
                    if (error instanceof FieldError fe) {
                        campo = fe.getField();
                    } else {
                        campo = error.getObjectName();
                    }

                    Map<String, String> erro = new HashMap<>();
                    erro.put("campo", campo);
                    erro.put("mensagem", error.getDefaultMessage());
                    return erro;
                })
                .toList();

        Map<String, Object> body = new HashMap<>();
        body.put("erros", erros);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // 409 - Documento duplicado
    @ExceptionHandler(DocumentoJaCadastradoException.class)
    public ResponseEntity<Map<String, Object>> handleDocumentoDuplicado(DocumentoJaCadastradoException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("mensagem", "Documento já cadastrado");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    // 400 - Outras regras de negócio
    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<Map<String, Object>> handleRegraDeNegocio(RegraDeNegocioException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("mensagem", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // (Opcional) 500 - Erro genérico
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("mensagem", "Erro interno no servidor");
        body.put("status", 500);
        body.put("timestamp", LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}


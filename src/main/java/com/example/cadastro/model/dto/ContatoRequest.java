package com.example.cadastro.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Representa um contato recebido na requisição.
 * NÃO é a entidade do banco, é só o formato de entrada da API.
 */
public class ContatoRequest {

    @NotBlank(message = "tipo é obrigatório (EMAIL ou TELEFONE)")
    private String tipo;        // EMAIL ou TELEFONE

    @NotBlank(message = "descricao do contato é obrigatória")
    private String descricao;   // email ou número de telefone

    @NotNull(message = "principal é obrigatório")
    private Boolean principal;

    // Getters e Setters

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Boolean getPrincipal() {
        return principal;
    }

    public void setPrincipal(Boolean principal) {
        this.principal = principal;
    }
}

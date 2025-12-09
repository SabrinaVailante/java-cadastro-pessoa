package com.example.cadastro.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Representa a entrada para criar/atualizar uma Pessoa via API.
 */
public class PessoaRequest {

    @NotBlank(message = "nomeCompleto é obrigatório")
    private String nomeCompleto;

    private String nomeSocial;

    @NotNull(message = "dataNascimento é obrigatória")
    @PastOrPresent(message = "dataNascimento não pode estar no futuro")
    private LocalDate dataNascimento;

    @NotBlank(message = "genero é obrigatório (MASCULINO, FEMININO, OUTRO)")
    private String genero;

    @NotBlank(message = "nacionalidade é obrigatória")
    private String nacionalidade;

    @NotBlank(message = "documento (CPF) é obrigatório")
    @Pattern(regexp = "\\d{11}", message = "documento deve ter 11 dígitos numéricos")
    private String documento;

    @NotNull(message = "contatos é obrigatório")
    @Size(min = 1, message = "deve haver pelo menos um contato")
    @Valid
    private List<ContatoRequest> contatos;

    @NotNull(message = "endereco é obrigatório")
    @Valid
    private EnderecoRequest endereco;

    // Getters e Setters

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getNomeSocial() {
        return nomeSocial;
    }

    public void setNomeSocial(String nomeSocial) {
        this.nomeSocial = nomeSocial;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getNacionalidade() {
        return nacionalidade;
    }

    public void setNacionalidade(String nacionalidade) {
        this.nacionalidade = nacionalidade;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public List<ContatoRequest> getContatos() {
        return contatos;
    }

    public void setContatos(List<ContatoRequest> contatos) {
        this.contatos = contatos;
    }

    public EnderecoRequest getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoRequest endereco) {
        this.endereco = endereco;
    }
}

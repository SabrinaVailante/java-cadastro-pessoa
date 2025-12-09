//o domain:
//representa o modelo do banco de dados.
//Cada classe dentro dele vira uma tabela no banco H2.

package com.example.cadastro.model.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "contatos")
public class Contato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // EMAIL ou TELEFONE (vamos manter como String por enquanto)
    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    // Email ou número de telefone
    @Column(name = "descricao", nullable = false, length = 255)
    private String descricao;

    @Column(name = "principal", nullable = false)
    private Boolean principal;

    // Muitos contatos para UMA pessoa
    @ManyToOne(optional = false)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;

    // -------- Getters e Setters --------

    public Long getId() {
        return id;
    }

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

    public Pessoa getPessoa() {
        return pessoa;
    }

    public void setPessoa(Pessoa pessoa) {
        this.pessoa = pessoa;
    }
}

package com.example.cadastro.service;

import com.example.cadastro.model.entity.Contato;
import com.example.cadastro.model.entity.Endereco;
import com.example.cadastro.model.entity.Pessoa;
import com.example.cadastro.model.dto.ContatoRequest;
import com.example.cadastro.model.dto.EnderecoRequest;
import com.example.cadastro.model.dto.PessoaRequest;
import com.example.cadastro.exception.DocumentoJaCadastradoException;
import com.example.cadastro.exception.RegraDeNegocioException;
import com.example.cadastro.model.dto.PessoaListaItemResponse;
import com.example.cadastro.model.dto.PessoaPageResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


// IMPORTS NOVOS:
import com.example.cadastro.model.dto.ContatoResponse;
import com.example.cadastro.model.dto.EnderecoResponse;
import com.example.cadastro.model.dto.PessoaResponse;

import com.example.cadastro.repository.PessoaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Camada de regras de negócio para Pessoa.
 * Aqui não tem HTTP, não tem JSON – só lógica de domínio.
 */
@Service
public class PessoaService {


    private final PessoaRepository pessoaRepository;

    // Injeção de dependência via construtor
    public PessoaService(PessoaRepository pessoaRepository) {
        this.pessoaRepository = pessoaRepository;
    }

    /**
     * Cria uma nova pessoa a partir do DTO de requisição.
     */
    public PessoaResponse criarPessoa(PessoaRequest request) {

        validarContatos(request.getContatos());

        if (pessoaRepository.existsByDocumento(request.getDocumento())) {
            throw new DocumentoJaCadastradoException(request.getDocumento());
        }

        Pessoa pessoa = mapearParaEntidade(request);

        Pessoa salva = pessoaRepository.save(pessoa);

        return mapearParaResponse(salva);
    }

    /**
     * Lista pessoas ativas com filtros e paginação.
     */
    public PessoaPageResponse listarPessoas(String nome, String documento, Pageable pageable) {

        Page<Pessoa> page = pessoaRepository.buscarPessoas(nome, documento, pageable);

        // Monta a lista de itens
        var itens = page.getContent().stream().map(p -> {
            PessoaListaItemResponse item = new PessoaListaItemResponse();
            item.setId(p.getId());
            item.setNomeCompleto(p.getNomeCompleto());
            item.setDataNascimento(p.getDataNascimento());
            item.setGenero(p.getGenero());
            item.setNacionalidade(p.getNacionalidade());
            item.setCpf(p.getDocumento());
            return item;
        }).toList();

        // Monta o DTO de página
        PessoaPageResponse resp = new PessoaPageResponse();
        resp.setContent(itens);
        resp.setPage(page.getNumber());
        resp.setSize(page.getSize());
        resp.setTotalPages(page.getTotalPages());
        resp.setTotalElements(page.getTotalElements());

        // Extrai o sort no formato "campo,direcao"
        String sortStr = page.getSort().stream()
                .findFirst()
                .map(order -> order.getProperty() + "," + order.getDirection().name().toLowerCase())
                .orElse("");
        resp.setSort(sortStr);

        return resp;
    }



    // =====================================================================
    // Regra: deve existir exatamente um contato principal por tipo
    // =====================================================================

    private void validarContatos(List<ContatoRequest> contatos) {

        // Já garantimos com @Size(min = 1) que lista não é vazia.
        // Aqui vamos garantir 1 principal por tipo.

        // Agrupa por tipo (EMAIL/TELEFONE) e conta quantos "principal = true"
        Map<String, Long> principaisPorTipo = contatos.stream()
                .filter(c -> Boolean.TRUE.equals(c.getPrincipal()))
                .collect(Collectors.groupingBy(
                        c -> c.getTipo().toUpperCase(),
                        Collectors.counting()
                ));

        for (String tipo : principaisPorTipo.keySet()) {
            long quantidade = principaisPorTipo.get(tipo);
            if (quantidade != 1) {
                throw new RegraDeNegocioException(
                        "Deve existir exatamente um contato principal para o tipo " + tipo
                );
            }
        }

        // Regra extra: pelo menos UM contato principal na lista toda
        long totalPrincipais = contatos.stream()
                .filter(c -> Boolean.TRUE.equals(c.getPrincipal()))
                .count();

        if (totalPrincipais == 0) {
            throw new RegraDeNegocioException("Deve haver pelo menos um contato principal");
        }
    }

    // =====================================================================
    // Mapeamento DTO -> Entidades
    // =====================================================================

    private Pessoa mapearParaEntidade(PessoaRequest dto) {
        Pessoa pessoa = new Pessoa();

        // Dados simples
        pessoa.setNomeCompleto(dto.getNomeCompleto()); // o set já coloca em UPPERCASE
        pessoa.setNomeSocial(dto.getNomeSocial());
        pessoa.setDataNascimento(dto.getDataNascimento());
        pessoa.setGenero(dto.getGenero());
        pessoa.setNacionalidade(dto.getNacionalidade());
        pessoa.setDocumento(dto.getDocumento());
        pessoa.setAtivo(true);
        pessoa.setDataCriacao(LocalDate.now());
        pessoa.setDataAtualizacao(LocalDate.now());

        // Contatos
        List<Contato> contatos = dto.getContatos().stream().map(cdto -> {
            Contato c = new Contato();
            c.setTipo(cdto.getTipo().toUpperCase());
            c.setDescricao(cdto.getDescricao());
            c.setPrincipal(cdto.getPrincipal());
            c.setPessoa(pessoa); // liga o contato à pessoa
            return c;
        }).toList();
        pessoa.setContatos(contatos);

        // Endereço
        EnderecoRequest edto = dto.getEndereco();
        Endereco endereco = new Endereco();
        endereco.setPessoa(pessoa);
        endereco.setLogradouro(edto.getLogradouro());
        endereco.setNumero(edto.getNumero());
        endereco.setComplemento(edto.getComplemento());
        endereco.setBairro(edto.getBairro());
        endereco.setCidade(edto.getCidade());
        endereco.setEstado(edto.getEstado());
        endereco.setCep(edto.getCep());
        endereco.setPais(edto.getPais());
        pessoa.setEndereco(endereco);

        return pessoa;
    }

    // =====================================================================
    // Mapeamento Entidade -> DTO de Resposta
    // =====================================================================

    private PessoaResponse mapearParaResponse(Pessoa pessoa) {
        PessoaResponse resp = new PessoaResponse();

        resp.setId(pessoa.getId());
        resp.setNomeCompleto(pessoa.getNomeCompleto());
        resp.setNomeSocial(pessoa.getNomeSocial());
        resp.setDataNascimento(pessoa.getDataNascimento());
        resp.setGenero(pessoa.getGenero());
        resp.setNacionalidade(pessoa.getNacionalidade());
        resp.setDocumento(pessoa.getDocumento());
        resp.setAtivo(pessoa.getAtivo());
        resp.setDataCriacao(pessoa.getDataCriacao());
        resp.setDataAtualizacao(pessoa.getDataAtualizacao());

        // -------- Contatos --------
        if (pessoa.getContatos() != null) {
            List<ContatoResponse> contatosResp = pessoa.getContatos().stream()
                    .map(c -> {
                        ContatoResponse cr = new ContatoResponse();
                        cr.setId(c.getId());
                        cr.setTipo(c.getTipo());
                        cr.setDescricao(c.getDescricao());
                        cr.setPrincipal(c.getPrincipal());
                        return cr;
                    })
                    .toList(); // ATENÇÃO: toList() com L maiúsculo

            resp.setContatos(contatosResp);
        }

        // -------- Endereço --------
        if (pessoa.getEndereco() != null) {
            EnderecoResponse er = new EnderecoResponse();
            er.setId(pessoa.getEndereco().getId());
            er.setLogradouro(pessoa.getEndereco().getLogradouro());
            er.setNumero(pessoa.getEndereco().getNumero());
            er.setComplemento(pessoa.getEndereco().getComplemento());
            er.setBairro(pessoa.getEndereco().getBairro());
            er.setCidade(pessoa.getEndereco().getCidade());
            er.setEstado(pessoa.getEndereco().getEstado());
            er.setCep(pessoa.getEndereco().getCep());
            er.setPais(pessoa.getEndereco().getPais());
            resp.setEndereco(er);
        }

        return resp;
    }

}

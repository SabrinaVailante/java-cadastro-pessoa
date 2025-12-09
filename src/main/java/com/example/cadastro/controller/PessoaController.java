package com.example.cadastro.controller;

import com.example.cadastro.model.dto.PessoaRequest;
import com.example.cadastro.service.PessoaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.example.cadastro.model.dto.PessoaResponse;
import com.example.cadastro.model.dto.PessoaPageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * Camada de API (HTTP).
 * Recebe JSON, chama o service, devolve JSON.
 */
@RestController
@RequestMapping("/pessoas")
public class PessoaController {

    private final PessoaService pessoaService;

    //redundante, resolve com lombok
    public PessoaController(PessoaService pessoaService) {
        this.pessoaService = pessoaService;
    }

    // POST /pessoas

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PessoaResponse criar(@Valid @RequestBody PessoaRequest request) {
        return pessoaService.criarPessoa(request);
    }

    // GET /pessoas?page=0&size=10&sort=nomeCompleto,asc&nome=ana&documento=123...
    @GetMapping
    public PessoaPageResponse listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nomeCompleto,asc") String sort,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String documento
    ) {

        // Validação simples da página negativa (depois podemos mandar pro handler)
        if (page < 0) {
            throw new IllegalArgumentException("O parâmetro 'page' não pode ser negativo.");
        }

        // Monta o objeto Sort a partir da string "campo,direcao"
        String[] partesSort = sort.split(",");
        String campo = partesSort[0];
        String direcaoStr = partesSort.length > 1 ? partesSort[1] : "asc";

        Sort.Direction direction = direcaoStr.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Sort sortObj = Sort.by(direction, campo);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        return pessoaService.listarPessoas(nome, documento, pageable);
    }




}

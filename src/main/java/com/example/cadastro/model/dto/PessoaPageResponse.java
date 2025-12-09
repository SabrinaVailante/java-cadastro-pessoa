package com.example.cadastro.model.dto;

import java.util.List;

/**
 * Representa a resposta paginada de GET /pessoas.
 */

public class PessoaPageResponse {

    private List<PessoaListaItemResponse> content;
    private int page;
    private int size;
    private int totalPages;
    private long totalElements;
    private String sort;

    public List<PessoaListaItemResponse> getContent() {
        return content;
    }

    public void setContent(List<PessoaListaItemResponse> content) {
        this.content = content;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }
}

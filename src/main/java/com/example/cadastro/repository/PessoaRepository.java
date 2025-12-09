package com.example.cadastro.repository;

import com.example.cadastro.model.entity.Pessoa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    boolean existsByDocumento(String documento);

    @Query("""
           SELECT p
           FROM Pessoa p
           WHERE p.ativo = true
             AND (:nome IS NULL OR UPPER(p.nomeCompleto) LIKE CONCAT('%', UPPER(:nome), '%'))
             AND (:documento IS NULL OR p.documento = :documento)
           """)
    Page<Pessoa> buscarPessoas(
            @Param("nome") String nome,
            @Param("documento") String documento,
            Pageable pageable
    );
}

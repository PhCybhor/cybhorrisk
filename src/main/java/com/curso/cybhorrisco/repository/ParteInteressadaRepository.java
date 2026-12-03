package com.curso.cybhorrisco.repository;

import com.curso.cybhorrisco.domain.ParteInteressada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ParteInteressadaRepository extends JpaRepository<ParteInteressada, Long>, JpaSpecificationExecutor<ParteInteressada> {
    boolean existsByPessoaId(Long pessoaId);

    @EntityGraph(attributePaths = "pessoa")
    Optional<ParteInteressada> findOneById(Long id);

    @Override
    @EntityGraph(attributePaths = "pessoa")
    Page<ParteInteressada> findAll(Specification<ParteInteressada> specification, Pageable pageable);
}

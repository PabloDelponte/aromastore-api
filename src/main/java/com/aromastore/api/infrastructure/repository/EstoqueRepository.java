package com.aromastore.api.infrastructure.repository;

import com.aromastore.api.domain.model.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstoqueRepository
        extends JpaRepository<Estoque, Long> {

    Optional<Estoque> findByUnidadeIdAndProdutoId(
            Long unidadeId, Long produtoId);

    List<Estoque> findByUnidadeId(Long unidadeId);

    List<Estoque> findByProdutoId(Long produtoId);
}

package com.aromastore.api.infrastructure.repository;

import com.aromastore.api.domain.model.Estoque;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EstoqueRepository
        extends JpaRepository<Estoque, Long> {

    Optional<Estoque> findByUnidadeIdAndProdutoId(
            Long unidadeId,
            Long produtoId);

    List<Estoque> findByUnidadeId(Long unidadeId);

    List<Estoque> findByProdutoId(Long produtoId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Estoque e WHERE e.id = :id")
    Optional<Estoque> buscarPorIdComBloqueio(
            @Param("id") Long id);

    @Query("""
        SELECT e.id FROM Estoque e
        WHERE e.unidade.id = :unidadeId
        AND e.produto.id = :produtoId
        """)
    Optional<Long> buscarIdPorUnidadeEProduto(
            @Param("unidadeId") Long unidadeId,
            @Param("produtoId") Long produtoId);
}

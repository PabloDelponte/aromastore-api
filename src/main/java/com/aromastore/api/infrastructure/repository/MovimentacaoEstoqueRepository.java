package com.aromastore.api.infrastructure.repository;

import com.aromastore.api.domain.model.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoEstoqueRepository
        extends JpaRepository<MovimentacaoEstoque, Long> {

    List<MovimentacaoEstoque>
        findByEstoqueIdOrderByDataMovimentacaoDesc(Long estoqueId);
}
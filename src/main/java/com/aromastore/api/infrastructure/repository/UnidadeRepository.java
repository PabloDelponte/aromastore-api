package com.aromastore.api.infrastructure.repository;

import com.aromastore.api.domain.model.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UnidadeRepository
        extends JpaRepository<Unidade, Long> {
}
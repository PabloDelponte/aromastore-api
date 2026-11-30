package com.aromastore.api.infrastructure.repository;

import com.aromastore.api.domain.model.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriaRepository
        extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findAllByOrderByDataHoraDesc();

    List<Auditoria> findByUsuarioIdOrderByDataHoraDesc(
            Long usuarioId
    );

    List<Auditoria> findByRecursoAndRecursoIdOrderByDataHoraDesc(
            String recurso,
            Long recursoId
    );
}
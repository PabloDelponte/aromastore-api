package com.aromastore.api.application.service;

import com.aromastore.api.domain.model.Auditoria;
import com.aromastore.api.infrastructure.repository.AuditoriaRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.util.List;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(
            AuditoriaRepository auditoriaRepository) {

        this.auditoriaRepository = auditoriaRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(
            String acao,
            String recurso,
            Long recursoId,
            String resultado) {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {

            throw new IllegalStateException(
                    "Não foi possível identificar o usuário da operação."
            );
        }

        Long usuarioId = Long.valueOf(jwt.getSubject());

        String perfil = jwt.getClaimAsString("perfil");

        Auditoria auditoria = new Auditoria(
                usuarioId,
                perfil,
                acao,
                recurso,
                recursoId,
                resultado
        );

        auditoriaRepository.save(auditoria);
    }

    @Transactional(readOnly = true)
    public List<Auditoria> listarTodas() {

        return auditoriaRepository
                .findAllByOrderByDataHoraDesc();
    }

    @Transactional(readOnly = true)
    public List<Auditoria> listarPorUsuario(Long usuarioId) {

        return auditoriaRepository
                .findByUsuarioIdOrderByDataHoraDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Auditoria> listarPorRecurso(
            String recurso,
            Long recursoId) {

        return auditoriaRepository
                .findByRecursoAndRecursoIdOrderByDataHoraDesc(
                        recurso,
                        recursoId
                );
    }
}
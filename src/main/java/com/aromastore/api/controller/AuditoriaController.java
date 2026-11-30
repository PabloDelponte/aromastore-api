package com.aromastore.api.controller;

import com.aromastore.api.domain.model.Auditoria;
import com.aromastore.api.application.service.AuditoriaService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/auditorias")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(
            AuditoriaService auditoriaService) {

        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public List<Auditoria> listarTodas() {

        return auditoriaService.listarTodas();
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Auditoria> listarPorUsuario(
            @PathVariable Long usuarioId) {

        return auditoriaService.listarPorUsuario(usuarioId);
    }

    @GetMapping("/recurso/{recurso}/{recursoId}")
    public List<Auditoria> listarPorRecurso(
            @PathVariable String recurso,
            @PathVariable Long recursoId) {

        return auditoriaService.listarPorRecurso(
                recurso.toUpperCase(Locale.ROOT),
                recursoId
        );
    }
}
package com.aromastore.api.controller;

import com.aromastore.api.application.service.UnidadeService;
import com.aromastore.api.domain.model.Unidade;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/unidades")
public class UnidadeController {

    private final UnidadeService service;

    public UnidadeController(UnidadeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Unidade> cadastrar(
            @Valid @RequestBody Unidade unidade) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.cadastrar(unidade));
    }

    @GetMapping
    public List<Unidade> listar() {
        return service.listarTodas();
    }

    @GetMapping("/{id}")
    public Unidade buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public Unidade atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Unidade unidade) {

        return service.atualizar(id, unidade);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(
            @PathVariable Long id) {

        service.desativar(id);

        return ResponseEntity.noContent().build();
    }
}
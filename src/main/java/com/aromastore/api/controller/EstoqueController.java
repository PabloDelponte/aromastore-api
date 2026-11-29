package com.aromastore.api.controller;

import com.aromastore.api.application.dto.EstoqueRequest;
import com.aromastore.api.application.dto.MovimentacaoEstoqueRequest;
import com.aromastore.api.application.service.EstoqueService;
import com.aromastore.api.domain.model.Estoque;
import com.aromastore.api.domain.model.MovimentacaoEstoque;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estoques")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Estoque> cadastrar(
            @Valid @RequestBody EstoqueRequest dados) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.cadastrar(dados));
    }

    @GetMapping
    public List<Estoque> listar() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public Estoque buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/unidade/{unidadeId}")
    public List<Estoque> listarPorUnidade(
            @PathVariable Long unidadeId) {

        return service.listarPorUnidade(unidadeId);
    }

    @GetMapping("/produto/{produtoId}")
    public List<Estoque> listarPorProduto(
            @PathVariable Long produtoId) {

        return service.listarPorProduto(produtoId);
    }

    @PostMapping("/{id}/entrada")
    public Estoque entrada(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest dados) {

        return service.entrada(id, dados.quantidade());
    }

    @PostMapping("/{id}/saida")
    public Estoque saida(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest dados) {

        return service.saida(id, dados.quantidade());
    }

    @GetMapping("/{id}/historico")
    public List<MovimentacaoEstoque> historico(
            @PathVariable Long id) {

        return service.historico(id);
    }
}
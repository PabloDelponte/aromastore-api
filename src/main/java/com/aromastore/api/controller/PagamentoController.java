
package com.aromastore.api.controller;

import com.aromastore.api.application.dto.PagamentoRequest;
import com.aromastore.api.application.service.PagamentoService;
import com.aromastore.api.domain.model.Pagamento;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(
            PagamentoService pagamentoService) {

        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pagamento processar(
            @Valid @RequestBody PagamentoRequest request) {

        return pagamentoService.processar(request);
    }

    @GetMapping
    public List<Pagamento> listarTodos() {

        return pagamentoService.listarTodos();
    }

    @GetMapping("/{id}")
    public Pagamento buscarPorId(
            @PathVariable Long id) {

        return pagamentoService.buscarPorId(id);
    }

    @GetMapping("/pedido/{pedidoId}")
    public List<Pagamento> listarPorPedido(
            @PathVariable Long pedidoId) {

        return pagamentoService.listarPorPedido(pedidoId);
    }
}

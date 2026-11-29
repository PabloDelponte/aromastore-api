package com.aromastore.api.controller;

import com.aromastore.api.application.dto.PedidoRequest;
import com.aromastore.api.application.service.PedidoService;
import com.aromastore.api.domain.model.Pedido;
import com.aromastore.api.domain.model.ItemPedido;
import com.aromastore.api.domain.model.CanalPedido;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido cadastrar(
            @Valid @RequestBody PedidoRequest request) {

        return pedidoService.cadastrar(request);
    }

    @GetMapping
    public List<Pedido> listarTodos(
            @RequestParam(required = false) CanalPedido canalPedido) {

        if (canalPedido != null) {
            return pedidoService.listarPorCanal(canalPedido);
        }

        return pedidoService.listarTodos();
    }

    @GetMapping("/{id}")
    public Pedido buscarPorId(@PathVariable Long id) {

        return pedidoService.buscarPorId(id);
    }

    @GetMapping("/unidade/{unidadeId}")
    public List<Pedido> listarPorUnidade(
            @PathVariable Long unidadeId) {

        return pedidoService.listarPorUnidade(unidadeId);
    }

    @GetMapping("/{id}/itens")
    public List<ItemPedido> listarItens(@PathVariable Long id) {

        return pedidoService.listarItens(id);
    }
}
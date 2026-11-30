package com.aromastore.api.application.service;

import com.aromastore.api.application.dto.PedidoRequest;
import com.aromastore.api.application.dto.ItemPedidoRequest;
import com.aromastore.api.domain.model.*;
import com.aromastore.api.exception.RecursoNaoEncontradoException;
import com.aromastore.api.infrastructure.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final EstoqueRepository estoqueRepository;
    private final UnidadeService unidadeService;
    private final ProdutoService produtoService;
    private final AuditoriaService auditoriaService;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ItemPedidoRepository itemPedidoRepository,
            EstoqueRepository estoqueRepository,
            UnidadeService unidadeService,
            ProdutoService produtoService,
            AuditoriaService auditoriaService) {

        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.estoqueRepository = estoqueRepository;
        this.unidadeService = unidadeService;
        this.produtoService = produtoService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public Pedido cadastrar(PedidoRequest request) {

        Unidade unidade = unidadeService.buscarPorId(request.unidadeId());

        if (!unidade.isAtiva()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A unidade está desativada.");
        }

        Map<Long, Long> quantidades = new HashMap<>();

        for (ItemPedidoRequest item : request.itens()) {

            quantidades.merge(
                    item.produtoId(),
                    item.quantidade().longValue(),
                    Long::sum);
        }

        for (Map.Entry<Long, Long> item : quantidades.entrySet()) {

            produtoService.buscarPorId(item.getKey());

            Estoque estoque = estoqueRepository
                    .findByUnidadeIdAndProdutoId(
                            unidade.getId(),
                            item.getKey())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Produto indisponível nesta unidade."));

            if (estoque.getQuantidade() < item.getValue()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Estoque insuficiente para o produto ID "
                                + item.getKey());
            }
        }

        Pedido pedido = new Pedido();

        pedido.setUnidade(unidade);
        pedido.setCanalPedido(request.canalPedido());
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.setValorTotal(BigDecimal.ZERO);

        pedido = pedidoRepository.save(pedido);

        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemPedidoRequest itemRequest : request.itens()) {

            Produto produto = produtoService.buscarPorId(
                    itemRequest.produtoId());

            BigDecimal subtotal = produto.getPreco().multiply(
                    BigDecimal.valueOf(itemRequest.quantidade()));

            ItemPedido item = new ItemPedido();

            item.setPedido(pedido);
            item.setProduto(produto);
            item.setQuantidade(itemRequest.quantidade());
            item.setPrecoUnitario(produto.getPreco());
            item.setSubtotal(subtotal);

            itemPedidoRepository.save(item);

            valorTotal = valorTotal.add(subtotal);
        }

        pedido.setValorTotal(valorTotal);

        Pedido pedidoSalvo = pedidoRepository.save(pedido);

        // Registro de auditoria da criação do pedido
        auditoriaService.registrar(
                "CRIACAO_PEDIDO",
                "PEDIDO",
                pedidoSalvo.getId(),
                "SUCESSO"
        );

        return pedidoSalvo;
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public Pedido buscarPorId(Long id) {

        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pedido não encontrado."));
    }

    public List<Pedido> listarPorCanal(CanalPedido canal) {
        return pedidoRepository.findByCanalPedido(canal);
    }

    public List<Pedido> listarPorUnidade(Long unidadeId) {

        unidadeService.buscarPorId(unidadeId);

        return pedidoRepository.findByUnidadeId(unidadeId);
    }

    public List<ItemPedido> listarItens(Long pedidoId) {

        buscarPorId(pedidoId);

        return itemPedidoRepository.findByPedidoId(pedidoId);
    }
}
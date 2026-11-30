package com.aromastore.api.application.service;

import com.aromastore.api.application.dto.PagamentoRequest;
import com.aromastore.api.domain.model.*;
import com.aromastore.api.infrastructure.repository.*;
import com.aromastore.api.infrastructure.gateway.GatewayPagamentoMock;
import com.aromastore.api.exception.RecursoNaoEncontradoException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final EstoqueRepository estoqueRepository;
    private final EstoqueService estoqueService;
    private final GatewayPagamentoMock gateway;
    private final AuditoriaService auditoriaService;

    public PagamentoService(
            PagamentoRepository pagamentoRepository,
            PedidoRepository pedidoRepository,
            ItemPedidoRepository itemPedidoRepository,
            EstoqueRepository estoqueRepository,
            EstoqueService estoqueService,
            GatewayPagamentoMock gateway,
            AuditoriaService auditoriaService) {

        this.pagamentoRepository = pagamentoRepository;
        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.estoqueRepository = estoqueRepository;
        this.estoqueService = estoqueService;
        this.gateway = gateway;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public Pagamento processar(PagamentoRequest request) {

        Pedido pedido = pedidoRepository
                .buscarPorIdComBloqueio(request.pedidoId())
                .orElseThrow(() ->
                    new RecursoNaoEncontradoException(
                        "Pedido não encontrado."));

        if (pagamentoRepository.existsByPedidoIdAndStatus(
                pedido.getId(),
                StatusPagamento.APROVADO)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este pedido já possui pagamento aprovado.");
        }

        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO
                && pedido.getStatus() != StatusPedido.PAGAMENTO_RECUSADO) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O pedido não está disponível para pagamento.");
        }

        if (!pedido.getUnidade().isAtiva()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A unidade está desativada.");
        }

        StatusPedido statusAnterior = pedido.getStatus();

        StatusPagamento resultado = gateway.processar(
                request.simularAprovacao());

        Pagamento pagamento = new Pagamento();

        pagamento.setPedido(pedido);
        pagamento.setFormaPagamento(request.formaPagamento());
        pagamento.setValor(pedido.getValorTotal());
        pagamento.setStatus(resultado);
        pagamento.setCodigoTransacao(
                gateway.gerarCodigoTransacao());

        if (resultado == StatusPagamento.APROVADO) {

            baixarEstoque(pedido);

            pedido.setStatus(
                    StatusPedido.PAGAMENTO_APROVADO);

        } else {

            pedido.setStatus(
                    StatusPedido.PAGAMENTO_RECUSADO);
        }

        pedidoRepository.save(pedido);

        Pagamento pagamentoSalvo =
                pagamentoRepository.save(pagamento);

        // Auditoria do processamento do pagamento
        auditoriaService.registrar(
                "PROCESSAMENTO_PAGAMENTO",
                "PAGAMENTO",
                pagamentoSalvo.getId(),
                resultado.name()
        );

        // Auditoria da alteração de status do pedido
        if (statusAnterior != pedido.getStatus()) {

            auditoriaService.registrar(
                    "ALTERACAO_STATUS_PEDIDO",
                    "PEDIDO",
                    pedido.getId(),
                    pedido.getStatus().name()
            );
        }

        return pagamentoSalvo;
    }

    private void baixarEstoque(Pedido pedido) {

        List<ItemPedido> itens =
                itemPedidoRepository.findByPedidoId(
                        pedido.getId());

        if (itens.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O pedido não possui itens.");
        }

        Map<Long, Long> quantidades = new TreeMap<>();

        for (ItemPedido item : itens) {

            quantidades.merge(
                    item.getProduto().getId(),
                    item.getQuantidade().longValue(),
                    Long::sum);
        }

        for (Map.Entry<Long, Long> item :
                quantidades.entrySet()) {

            if (item.getValue() > Integer.MAX_VALUE) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Quantidade solicitada excede o limite.");
            }

            Long estoqueId = estoqueRepository
                    .buscarIdPorUnidadeEProduto(
                            pedido.getUnidade().getId(),
                            item.getKey())
                    .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Produto indisponível nesta unidade."));

            estoqueService.saida(
                    estoqueId,
                    item.getValue().intValue());
        }
    }

    public List<Pagamento> listarTodos() {

        return pagamentoRepository.findAll();
    }

    public Pagamento buscarPorId(Long id) {

        return pagamentoRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNaoEncontradoException(
                        "Pagamento não encontrado."));
    }

    public List<Pagamento> listarPorPedido(Long pedidoId) {

        if (!pedidoRepository.existsById(pedidoId)) {

            throw new RecursoNaoEncontradoException(
                    "Pedido não encontrado.");
        }

        return pagamentoRepository.findByPedidoId(pedidoId);
    }
}
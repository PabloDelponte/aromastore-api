package com.aromastore.api.application.service;

import com.aromastore.api.application.dto.EstoqueRequest;
import com.aromastore.api.domain.model.Estoque;
import com.aromastore.api.domain.model.Produto;
import com.aromastore.api.domain.model.Unidade;
import com.aromastore.api.domain.model.MovimentacaoEstoque;
import com.aromastore.api.infrastructure.repository.EstoqueRepository;
import com.aromastore.api.infrastructure.repository.MovimentacaoEstoqueRepository;
import com.aromastore.api.exception.RecursoNaoEncontradoException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class EstoqueService {

    private final EstoqueRepository repository;
    private final ProdutoService produtoService;
    private final UnidadeService unidadeService;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final AuditoriaService auditoriaService;

    public EstoqueService(
            EstoqueRepository repository,
            ProdutoService produtoService,
            UnidadeService unidadeService,
            MovimentacaoEstoqueRepository movimentacaoRepository,
            AuditoriaService auditoriaService) {

        this.repository = repository;
        this.produtoService = produtoService;
        this.unidadeService = unidadeService;
        this.movimentacaoRepository = movimentacaoRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public Estoque cadastrar(EstoqueRequest dados) {

        Unidade unidade = unidadeService.buscarPorId(
                dados.unidadeId());

        Produto produto = produtoService.buscarPorId(
                dados.produtoId());

        if (!unidade.isAtiva()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unidade está desativada.");
        }

        if (repository.findByUnidadeIdAndProdutoId(
                dados.unidadeId(),
                dados.produtoId()).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Produto já possui estoque nesta unidade.");
        }

        Estoque estoque = new Estoque();

        estoque.setUnidade(unidade);
        estoque.setProduto(produto);
        estoque.setQuantidade(dados.quantidade());

        estoque = repository.save(estoque);

        if (dados.quantidade() > 0) {
            movimentacaoRepository.save(
                new MovimentacaoEstoque(
                    estoque,
                    MovimentacaoEstoque.Tipo.ENTRADA,
                    dados.quantidade(),
                    0,
                    dados.quantidade()
                )
            );
        }

        // Auditoria do cadastro de estoque
        auditoriaService.registrar(
                "CADASTRO_ESTOQUE",
                "ESTOQUE",
                estoque.getId(),
                "SUCESSO"
        );

        return estoque;
    }

    public List<Estoque> listarTodos() {
        return repository.findAll();
    }

    public Estoque buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new RecursoNaoEncontradoException(
                        "Estoque não encontrado: " + id));
    }

    public List<Estoque> listarPorUnidade(Long unidadeId) {
        unidadeService.buscarPorId(unidadeId);
        return repository.findByUnidadeId(unidadeId);
    }

    public List<Estoque> listarPorProduto(Long produtoId) {
        produtoService.buscarPorId(produtoId);
        return repository.findByProdutoId(produtoId);
    }

    @Transactional
    public Estoque entrada(Long id, Integer quantidade) {

        validarQuantidade(quantidade);

        // Bloqueia o estoque durante a movimentação.
        Estoque estoque = repository.buscarPorIdComBloqueio(id)
                .orElseThrow(() ->
                    new RecursoNaoEncontradoException(
                        "Estoque não encontrado: " + id));

        validarUnidadeAtiva(estoque);

        Integer saldoAnterior = estoque.getQuantidade();

        if (quantidade > Integer.MAX_VALUE - saldoAnterior) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Limite de estoque excedido.");
        }

        Integer saldoAtual = saldoAnterior + quantidade;

        estoque.setQuantidade(saldoAtual);

        repository.save(estoque);

        movimentacaoRepository.save(
            new MovimentacaoEstoque(
                estoque,
                MovimentacaoEstoque.Tipo.ENTRADA,
                quantidade,
                saldoAnterior,
                saldoAtual
            )
        );

        // Auditoria da entrada de estoque
        auditoriaService.registrar(
                "ENTRADA_ESTOQUE",
                "ESTOQUE",
                estoque.getId(),
                "SUCESSO"
        );

        return estoque;
    }

    @Transactional
    public Estoque saida(Long id, Integer quantidade) {

        validarQuantidade(quantidade);

        // Bloqueia o estoque durante a movimentação.
        Estoque estoque = repository.buscarPorIdComBloqueio(id)
                .orElseThrow(() ->
                    new RecursoNaoEncontradoException(
                        "Estoque não encontrado: " + id));

        validarUnidadeAtiva(estoque);

        Integer saldoAnterior = estoque.getQuantidade();

        if (quantidade > saldoAnterior) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Estoque insuficiente.");
        }

        Integer saldoAtual = saldoAnterior - quantidade;

        estoque.setQuantidade(saldoAtual);

        repository.save(estoque);

        movimentacaoRepository.save(
            new MovimentacaoEstoque(
                estoque,
                MovimentacaoEstoque.Tipo.SAIDA,
                quantidade,
                saldoAnterior,
                saldoAtual
            )
        );

        // Auditoria da saída de estoque
        auditoriaService.registrar(
                "SAIDA_ESTOQUE",
                "ESTOQUE",
                estoque.getId(),
                "SUCESSO"
        );

        return estoque;
    }

    public List<MovimentacaoEstoque> historico(Long id) {

        buscarPorId(id);

        return movimentacaoRepository
                .findByEstoqueIdOrderByDataMovimentacaoDesc(id);
    }

    private void validarQuantidade(Integer quantidade) {

        if (quantidade == null || quantidade <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A quantidade deve ser maior que zero.");
        }
    }

    private void validarUnidadeAtiva(Estoque estoque) {

        if (!estoque.getUnidade().isAtiva()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unidade está desativada.");
        }
    }
}
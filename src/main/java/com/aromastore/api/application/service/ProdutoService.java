package com.aromastore.api.application.service;

import com.aromastore.api.domain.model.Produto;
import com.aromastore.api.infrastructure.repository.ProdutoRepository;
import com.aromastore.api.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public Produto cadastrar(Produto produto) {
        return repository.save(produto);
    }

    public List<Produto> listarTodos() {
        return repository.findAll();
    }

    public Produto buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new RecursoNaoEncontradoException(
                        "Produto não encontrado: " + id));
    }

    public Produto atualizar(Long id, Produto dados) {
        Produto produto = buscarPorId(id);

        produto.setNome(dados.getNome());
        produto.setFragrancia(dados.getFragrancia());
        produto.setPreco(dados.getPreco());
        produto.setDescricao(dados.getDescricao());

        return repository.save(produto);
    }

    public void excluir(Long id) {
        Produto produto = buscarPorId(id);
        repository.delete(produto);
    }
}
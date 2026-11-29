package com.aromastore.api.application.service;

import com.aromastore.api.domain.model.Unidade;
import com.aromastore.api.infrastructure.repository.UnidadeRepository;
import com.aromastore.api.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UnidadeService {

    private final UnidadeRepository repository;

    public UnidadeService(UnidadeRepository repository) {
        this.repository = repository;
    }

    public Unidade cadastrar(Unidade unidade) {
        return repository.save(unidade);
    }

    public List<Unidade> listarTodas() {
        return repository.findAll();
    }

    public Unidade buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new RecursoNaoEncontradoException(
                        "Unidade não encontrada: " + id
                    ));
    }

    public Unidade atualizar(Long id, Unidade dados) {
        Unidade unidade = buscarPorId(id);

        unidade.setNome(dados.getNome());
        unidade.setEndereco(dados.getEndereco());
        unidade.setCidade(dados.getCidade());
        unidade.setEstado(dados.getEstado());
        unidade.setAtiva(dados.isAtiva());

        return repository.save(unidade);
    }

    public void desativar(Long id) {
        Unidade unidade = buscarPorId(id);
        unidade.setAtiva(false);
        repository.save(unidade);
    }
}
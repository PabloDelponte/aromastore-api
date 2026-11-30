package com.aromastore.api.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "auditorias")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 30)
    private String perfil;

    @Column(nullable = false, length = 100)
    private String acao;

    @Column(nullable = false, length = 50)
    private String recurso;

    @Column(nullable = false)
    private Long recursoId;

    @Column(nullable = false, length = 30)
    private String resultado;

    @Column(nullable = false, updatable = false)
    private Instant dataHora = Instant.now();

    public Auditoria() {
    }

    public Auditoria(
            Long usuarioId,
            String perfil,
            String acao,
            String recurso,
            Long recursoId,
            String resultado) {

        this.usuarioId = usuarioId;
        this.perfil = perfil;
        this.acao = acao;
        this.recurso = recurso;
        this.recursoId = recursoId;
        this.resultado = resultado;
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getPerfil() {
        return perfil;
    }

    public String getAcao() {
        return acao;
    }

    public String getRecurso() {
        return recurso;
    }

    public Long getRecursoId() {
        return recursoId;
    }

    public String getResultado() {
        return resultado;
    }

    public Instant getDataHora() {
        return dataHora;
    }
}
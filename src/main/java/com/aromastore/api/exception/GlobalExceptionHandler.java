package com.aromastore.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(
            RecursoNaoEncontradoException ex) {

        Map<String, Object> erro = new LinkedHashMap<>();

        erro.put("timestamp", Instant.now());
        erro.put("status", 404);
        erro.put("codigo", "RECURSO_NAO_ENCONTRADO");
        erro.put("mensagem", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(erro);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarValidacao(
            MethodArgumentNotValidException ex) {

        Map<String, String> campos = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(erro ->
                campos.put(
                    erro.getField(),
                    erro.getDefaultMessage()
                )
        );

        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put("timestamp", Instant.now());
        resposta.put("status", 400);
        resposta.put("codigo", "DADOS_INVALIDOS");
        resposta.put("mensagem", "Erro na validação dos dados.");
        resposta.put("campos", campos);

        return ResponseEntity.badRequest().body(resposta);
    }
}
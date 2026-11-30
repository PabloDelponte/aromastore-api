package com.aromastore.api.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private Map<String, Object> criarErro(
            int status,
            String codigo,
            String mensagem) {

        Map<String, Object> erro = new LinkedHashMap<>();

        erro.put("timestamp", Instant.now());
        erro.put("status", status);
        erro.put("codigo", codigo);
        erro.put("mensagem", mensagem);

        return erro;
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(
            RecursoNaoEncontradoException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(criarErro(
                        404,
                        "RECURSO_NAO_ENCONTRADO",
                        ex.getMessage()
                ));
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

        Map<String, Object> resposta = criarErro(
                400,
                "DADOS_INVALIDOS",
                "Erro na validação dos dados."
        );

        resposta.put("campos", campos);

        return ResponseEntity.badRequest().body(resposta);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> tratarRegraNegocio(
            ResponseStatusException ex) {

        int status = ex.getStatusCode().value();

        String codigo = switch (status) {
            case 400 -> "REQUISICAO_INVALIDA";
            case 401 -> "NAO_AUTENTICADO";
            case 403 -> "ACESSO_NEGADO";
            case 404 -> "RECURSO_NAO_ENCONTRADO";
            case 409 -> "CONFLITO_REGRA_NEGOCIO";
            case 422 -> "REGRA_NEGOCIO_INVALIDA";
            default -> "ERRO_REQUISICAO";
        };

        String mensagem = ex.getReason() != null
                ? ex.getReason()
                : "Não foi possível processar a solicitação.";

        if (status >= 500) {
            logger.error("Falha interna na aplicação.", ex);
            mensagem = "Ocorreu um erro interno no servidor.";
            codigo = "ERRO_INTERNO";
        }

        return ResponseEntity.status(ex.getStatusCode())
                .body(criarErro(status, codigo, mensagem));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> tratarJsonInvalido(
            HttpMessageNotReadableException ex) {

        return ResponseEntity.badRequest()
                .body(criarErro(
                        400,
                        "JSON_INVALIDO",
                        "O corpo da requisição contém dados inválidos."
                ));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> tratarParametroInvalido(
            MethodArgumentTypeMismatchException ex) {

        return ResponseEntity.badRequest()
                .body(criarErro(
                        400,
                        "PARAMETRO_INVALIDO",
                        "O parâmetro informado possui um valor inválido."
                ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> tratarIntegridade(
            DataIntegrityViolationException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(criarErro(
                        409,
                        "CONFLITO_DE_DADOS",
                        "A operação viola uma restrição do banco de dados."
                ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> tratarAcessoNegado(
            AccessDeniedException ex) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(criarErro(
                        403,
                        "ACESSO_NEGADO",
                        "Você não possui permissão para acessar este recurso."
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> tratarErroInterno(
            Exception ex) {

        logger.error("Erro interno não tratado na AromaStore API.", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(criarErro(
                        500,
                        "ERRO_INTERNO",
                        "Ocorreu um erro interno no servidor."
                ));
    }
}
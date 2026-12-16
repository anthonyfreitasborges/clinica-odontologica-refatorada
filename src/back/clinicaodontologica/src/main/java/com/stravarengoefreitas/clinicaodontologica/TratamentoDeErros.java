package com.stravarengoefreitas.clinicaodontologica;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Padroniza todas as respostas de erro da API no formato {"mensagem": "..."}.
 * Sem esta classe o Spring Boot não envia o texto das ResponseStatusException ao cliente.
 */
@RestControllerAdvice
public class TratamentoDeErros extends ResponseEntityExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(TratamentoDeErros.class);

    public record Erro(String mensagem) {}

    // Trata ResponseStatusException e as exceções padrão do Spring MVC
    // (JSON inválido, parâmetro faltando, método não permitido, upload grande demais...).
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {
        String mensagem = null;
        if (ex instanceof ResponseStatusException erro) {
            mensagem = erro.getReason();
        }
        if (mensagem == null || mensagem.isBlank()) {
            mensagem = mensagemPadrao(statusCode);
        }
        if (statusCode.is5xxServerError()) {
            LOGGER.error("Erro {} na requisição: {}", statusCode.value(), ex.getMessage());
        }
        return ResponseEntity.status(statusCode).headers(headers).body(new Erro(mensagem));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Erro> argumentoInvalido(IllegalArgumentException ex) {
        String mensagem = ex.getMessage() == null || ex.getMessage().isBlank()
                ? mensagemPadrao(HttpStatus.BAD_REQUEST) : ex.getMessage();
        return ResponseEntity.badRequest().body(new Erro(mensagem));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Erro> violacaoDeIntegridade(DataIntegrityViolationException ex) {
        LOGGER.warn("Violação de integridade: {}", ex.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new Erro("A operação conflita com dados já cadastrados."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Erro> acessoNegado(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new Erro(mensagemPadrao(HttpStatus.FORBIDDEN)));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Erro> erroInesperado(Exception ex) {
        LOGGER.error("Erro inesperado", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new Erro(mensagemPadrao(HttpStatus.INTERNAL_SERVER_ERROR)));
    }

    private static String mensagemPadrao(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "Dados inválidos na requisição.";
            case 401 -> "Sessão expirada. Faça login novamente.";
            case 403 -> "Você não tem permissão para esta ação.";
            case 404 -> "Registro não encontrado.";
            case 405 -> "Operação não permitida.";
            case 409 -> "A operação conflita com dados já cadastrados.";
            case 413 -> "Arquivo grande demais.";
            case 429 -> "Muitas tentativas. Aguarde um pouco e tente novamente.";
            case 502, 503 -> "Serviço temporariamente indisponível.";
            default -> "Erro interno no servidor.";
        };
    }
}

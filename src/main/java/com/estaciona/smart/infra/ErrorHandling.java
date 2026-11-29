package com.estaciona.smart.infra;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class ErrorHandling {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleBusinessRule(IllegalArgumentException e) {
        return error(HttpStatus.BAD_REQUEST, "REGRA_DE_NEGOCIO", e.getMessage());
    }
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(EntityNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO",e.getMessage());
    }
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(ConflictException e) {
        return error(HttpStatus.CONFLICT,"CONFLITO", e.getMessage());
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException e){
        log.warn("Violação de integridade", e);
        return error(HttpStatus.CONFLICT,"CONFLITO", "A operação conflita com dados já existentes");
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<ValidationError>> handleValidation(MethodArgumentNotValidException e){
        return ResponseEntity.badRequest().body(e.getFieldErrors().stream().map(ValidationError::new).toList());
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleReadableJson(HttpMessageNotReadableException e){
        InvalidFormatException format = null;
        boolean brokenJson = false;
        for(Throwable t = e; t != null; t = t.getCause() ) {
            if(t instanceof InvalidFormatException f) {
                format = f;
                break;
            }
            if (t instanceof StreamReadException) {
                brokenJson = true;
            }
        }
        if(format != null) {
            Class<?> target = format.getTargetType();
            if(target != null && target.isEnum()){
                return error(HttpStatus.BAD_REQUEST, "TIPO_INVALIDO", "Valor '" + format.getValue() + "' não é aceito. Use um destes: " + Arrays.toString(target.getEnumConstants()));
            }
            return error(HttpStatus.BAD_REQUEST, "VALOR_INVALIDO", "Valor '" + format.getValue() + "' inválido para o tipo esperado.");

        }
        return error(HttpStatus.BAD_REQUEST, "JSON_INVALIDO", brokenJson ? "JSON malformado. Verifique vírgulas, chaves e aspas." : "Corpo da requisição ausente ou ilegível.");
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handle400(MethodArgumentTypeMismatchException e){
        return error(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", "Valor '" + e.getValue() + "' inválido para '" + e.getName() + "'.");
    }
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ApiError> handleInvalidSort(PropertyReferenceException e){
        return error(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", "Campo de ordenação inválido: '" + e.getPropertyName() + "'");
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParameter(MissingServletRequestParameterException e){
        return error(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", "Parâmetro obrigatório ausente: '" + e.getParameterName() + "'");
    }
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e){
        return error(HttpStatus.METHOD_NOT_ALLOWED, "METODO_NAO_PERMITIDO", "Método '" + e.getMethod() + "' não é permitido para esta rota.");
    }
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException e){
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "TIPO_MIDIA_NAO_SUPORTADO", "Content-Type não suportado. Use application/json.");
    }
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleRuleNotFound(NoResourceFoundException e){
        return error(HttpStatus.NOT_FOUND, "ROTA_NAO_ENCONTRADA", "Rota não encontrada.");
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception e) {
        log.error("Erro inesperado", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "ERRO_INTERNO", "Erro interno. Tente novamente mais tarde.");
    }
    private ResponseEntity<ApiError> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, message));
    }
    public record ValidationError(String field, String message) {
        public ValidationError(FieldError error) {
            this(error.getField(), error.getDefaultMessage());
        }
    }

    public record ApiError(String code, String message){}
}

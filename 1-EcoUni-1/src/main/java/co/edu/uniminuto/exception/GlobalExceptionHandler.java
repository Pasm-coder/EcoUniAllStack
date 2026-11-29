package co.edu.uniminuto.exception;

import org.springframework.web.bind.MissingServletRequestParameterException;

import org.springframework.web.HttpMediaTypeNotSupportedException;

import org.springframework.web.servlet.resource.NoResourceFoundException;

import org.springframework.web.HttpRequestMethodNotSupportedException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
        LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> errors) {

        ApiError response = new ApiError(
            LocalDateTime.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getRequestURI(),
            errors
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler({
        ResourceNotFoundException.class,
        BusinessException.class,
        DuplicateResourceException.class,
        ForbiddenException.class,
        UnauthorizedException.class
    })
    public ResponseEntity<ApiError> handleCustomException(
            RuntimeException ex,
            HttpServletRequest request) {

        ResponseStatus annotation =
            ex.getClass().getAnnotation(ResponseStatus.class);

        HttpStatus status = annotation != null
            ? annotation.value()
            : HttpStatus.BAD_REQUEST;

        return buildResponse(
            status,
            ex.getMessage(),
            request,
            Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.putIfAbsent(
                error.getField(),
                error.getDefaultMessage()
            )
        );

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Los datos enviados no son válidos",
            request,
            errors
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getConstraintViolations().forEach(error ->
            errors.put(
                error.getPropertyPath().toString(),
                error.getMessage()
            )
        );

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Error de validación",
            request,
            errors
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleInvalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "El formato de los datos enviados es incorrecto",
            request,
            Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "El parámetro " + ex.getName() + " no es válido",
            request,
            Map.of()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDatabaseConflict(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.CONFLICT,
            "La operación incumple una restricción de la base de datos",
            request,
            Map.of()
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(
            AuthenticationException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.UNAUTHORIZED,
            "Credenciales inválidas o autenticación requerida",
            request,
            Map.of()
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.FORBIDDEN,
            "No tiene permisos para realizar esta operación",
            request,
            Map.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedError(
            Exception ex,
            HttpServletRequest request) {

        log.error("Error interno del servidor", ex);

        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocurrió un error interno en el servidor",
            request,
            Map.of()
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException ex,
            jakarta.servlet.http.HttpServletRequest request) {

        java.util.Map<String, Object> error = new java.util.LinkedHashMap<>();
        error.put("timestamp", java.time.LocalDateTime.now());
        error.put("status", 405);
        error.put("error", org.springframework.http.HttpStatus.valueOf(405).getReasonPhrase());
        error.put("message", "Metodo HTTP no permitido");
        error.put("path", request.getRequestURI());

        return org.springframework.http.ResponseEntity.status(405).body(error);
    }


    @ExceptionHandler(NoResourceFoundException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> handleResourceNotFound(
            NoResourceFoundException ex,
            jakarta.servlet.http.HttpServletRequest request) {

        java.util.Map<String, Object> error = new java.util.LinkedHashMap<>();
        error.put("timestamp", java.time.LocalDateTime.now());
        error.put("status", 404);
        error.put("error", org.springframework.http.HttpStatus.valueOf(404).getReasonPhrase());
        error.put("message", "Recurso no encontrado");
        error.put("path", request.getRequestURI());

        return org.springframework.http.ResponseEntity.status(404).body(error);
    }


    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException ex,
            jakarta.servlet.http.HttpServletRequest request) {

        java.util.Map<String, Object> error = new java.util.LinkedHashMap<>();
        error.put("timestamp", java.time.LocalDateTime.now());
        error.put("status", 415);
        error.put("error", org.springframework.http.HttpStatus.valueOf(415).getReasonPhrase());
        error.put("message", "Formato de contenido no soportado");
        error.put("path", request.getRequestURI());

        return org.springframework.http.ResponseEntity.status(415).body(error);
    }


    @ExceptionHandler(MissingServletRequestParameterException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> handleMissingParameter(
            MissingServletRequestParameterException ex,
            jakarta.servlet.http.HttpServletRequest request) {

        java.util.Map<String, Object> error = new java.util.LinkedHashMap<>();
        error.put("timestamp", java.time.LocalDateTime.now());
        error.put("status", 400);
        error.put("error", org.springframework.http.HttpStatus.valueOf(400).getReasonPhrase());
        error.put("message", "Falta un parametro obligatorio");
        error.put("path", request.getRequestURI());

        return org.springframework.http.ResponseEntity.status(400).body(error);
    }

}

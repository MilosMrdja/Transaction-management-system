package com.tmsserver.adapter.exception.handler;

import com.tmsserver.adapter.exception.BadRequestError;
import com.tmsserver.adapter.exception.NotFoundError;
import com.tmsserver.adapter.exception.ServerError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    private Map<String, Object> buildBody(HttpStatus status, String error, String message, WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        body.put("path", request.getDescription(false).replace("uri=", ""));
        return body;
    }

    @ExceptionHandler(BadRequestError.class)
    public ResponseEntity<Object> handleBadRequest(BadRequestError ex, WebRequest request) {
        return new ResponseEntity<>(
                buildBody(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request),
                HttpStatus.BAD_REQUEST
        );
    }


    @ExceptionHandler(NotFoundError.class)
    public ResponseEntity<Object> handleNotFound(NotFoundError ex, WebRequest request) {
        return new ResponseEntity<>(
                buildBody(HttpStatus.NOT_FOUND, "Resource Not Found", ex.getMessage(), request),
                HttpStatus.NOT_FOUND
        );
    }

    @ExceptionHandler(ServerError.class)
    public ResponseEntity<Object> handleServerError(ServerError ex, WebRequest request) {
        return new ResponseEntity<>(
                buildBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", ex.getMessage(), request),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .reduce((msg1, msg2) -> msg1 + "; " + msg2)
                .orElse("Validation failed");

        return new ResponseEntity<>(
                buildBody(HttpStatus.BAD_REQUEST, "Validation Failed", errors, request),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(UncheckedIOException.class)
    public ResponseEntity<Object> handleIOException(UncheckedIOException ex, WebRequest request) {
        return new ResponseEntity<>(
                buildBody(HttpStatus.INTERNAL_SERVER_ERROR, "Database Storage Error",
                        "The system was unable to read or write data files.", request),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Object> handleDataCorruption(IllegalStateException ex, WebRequest request) {
        return new ResponseEntity<>(
                buildBody(HttpStatus.INTERNAL_SERVER_ERROR, "Data Corruption Error",
                        ex.getMessage(), request),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            jakarta.servlet.http.HttpServletRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");

        String message = "Malformed JSON request or invalid field format.";
        if (ex.getMessage() != null && ex.getMessage().contains("java.time.LocalDate")) {
            message = "Invalid date format. Expected format is yyyy-MM-dd.";
        }

        body.put("message", message);
        body.put("path", request.getRequestURI());

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGeneric(Exception ex, WebRequest request) {
        return new ResponseEntity<>(
                buildBody(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", ex.getMessage(), request),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}
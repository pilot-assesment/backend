package com.flightline.catalogue;

import com.flightline.config.InvalidConfigurationException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);
    public record ApiError(int status, String code, String message, String path, Instant timestamp) { }
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException error, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, "NOT_FOUND", error.getMessage(), request);
    }
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> unknownPath(NoResourceFoundException error, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, "NOT_FOUND", "Resource not found.", request);
    }
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> validation(HandlerMethodValidationException error, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "INVALID_IDENTIFIER", "Identifiers must contain lowercase letters, digits and single hyphens.", request);
    }
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> method(HttpRequestMethodNotSupportedException error, HttpServletRequest request) {
        var headers = new HttpHeaders();
        var supportedMethods = error.getSupportedHttpMethods();
        if (supportedMethods != null) headers.setAllow(supportedMethods);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(headers)
                .body(new ApiError(405, "METHOD_NOT_ALLOWED", "This catalogue is read-only.", request.getRequestURI(), Instant.now()));
    }
    @ExceptionHandler(InvalidConfigurationException.class)
    public ResponseEntity<ApiError> configuration(InvalidConfigurationException error, HttpServletRequest request) {
        LOG.error("Invalid stored configuration", error);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "INVALID_CONFIGURATION", "The exercise configuration is unavailable. Please try again later.", request);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception error, HttpServletRequest request) {
        LOG.error("Catalogue request failed", error);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "The catalogue is temporarily unavailable. Please try again later.", request);
    }
    private ResponseEntity<ApiError> response(HttpStatus status, String code, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ApiError(status.value(), code, message, request.getRequestURI(), Instant.now()));
    }
}

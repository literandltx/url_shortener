package com.literandltx.server.exception;

import com.literandltx.server.exception.custom.ShortCodeAlreadyExistsException;
import com.literandltx.server.exception.custom.ShortLinkExpiredException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Default Global Exception Handler
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleAll(final Exception exception) {
        log.error("Unexpected error", exception);

        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", "Unexpected error occurred.");
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Object> handleEntityNotFound(final EntityNotFoundException exception) {
        log.info("Entity not found: {}", exception.getMessage());

        return build(HttpStatus.NOT_FOUND, exception.getMessage(), "Resource not found.");
    }

    @ExceptionHandler(ShortCodeAlreadyExistsException.class)
    public ResponseEntity<Object> handleShortCodeExists(final ShortCodeAlreadyExistsException exception) {
        log.info("Short code conflict: {}", exception.getMessage());

        return build(HttpStatus.CONFLICT, exception.getMessage(), "Resource already exists.");
    }

    @ExceptionHandler(ShortLinkExpiredException.class)
    public ResponseEntity<Object> handleShortLinkExpired(final ShortLinkExpiredException exception) {
        log.info("Expired link: {}", exception.getMessage());

        return build(HttpStatus.GONE, exception.getMessage(), "Resource has expired.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgument(final IllegalArgumentException exception) {
        log.info("Bad request: {}", exception.getMessage());

        return build(HttpStatus.BAD_REQUEST, exception.getMessage(), "Invalid request.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidation(final MethodArgumentNotValidException exception) {
        final String message = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return build(HttpStatus.BAD_REQUEST, message, "Validation failed.");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleUnreadableBody(final HttpMessageNotReadableException exception) {
        return build(HttpStatus.BAD_REQUEST, "Malformed request body", "Invalid request.");
    }

    private ResponseEntity<Object> build(final HttpStatus status, final String message, final String error) {
        final ApiError apiError = new ApiError(status, message, error);

        return new ResponseEntity<>(apiError, new HttpHeaders(), apiError.getStatus());
    }
}

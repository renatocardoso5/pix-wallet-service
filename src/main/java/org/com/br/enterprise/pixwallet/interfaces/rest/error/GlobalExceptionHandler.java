package org.com.br.enterprise.pixwallet.interfaces.rest.error;

import jakarta.servlet.http.HttpServletRequest;
import org.com.br.enterprise.pixwallet.application.exception.InsufficientFundsException;
import org.com.br.enterprise.pixwallet.application.exception.NotFoundException;
import org.com.br.enterprise.pixwallet.application.exception.ValidationException;
import org.com.br.enterprise.pixwallet.infrastructure.logging.FinancialLogger;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiProblem> handleNotFound(NotFoundException e, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiProblem.of(HttpStatus.NOT_FOUND, "not_found", e.getMessage(), req));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiProblem> handleValidation(ValidationException e, HttpServletRequest req) {
        return ResponseEntity.badRequest()
                .body(ApiProblem.of(HttpStatus.BAD_REQUEST, "validation_error", e.getMessage(), req));
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ApiProblem> handleInsufficientFunds(InsufficientFundsException e, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiProblem.of(HttpStatus.UNPROCESSABLE_ENTITY, "insufficient_funds", e.getMessage(), req));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiProblem> handleConstraint(DataIntegrityViolationException e, HttpServletRequest req) {

        if (e.getMessage().contains("uq_idempotency")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiProblem.of(HttpStatus.CONFLICT, "idempotency_conflict",
                            "A request with this idempotency key is already being processed", req));
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiProblem.of(HttpStatus.CONFLICT, "constraint_violation",
                        "A data integrity constraint was violated", req));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiProblem> handleGeneric(Exception e, HttpServletRequest req) {

        FinancialLogger.info("api.unexpected_error", Map.of("path", req.getRequestURI(),
                "error", e.getClass().getSimpleName()));

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiProblem.of(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error",
                        "Unexpected error", req));
    }
}


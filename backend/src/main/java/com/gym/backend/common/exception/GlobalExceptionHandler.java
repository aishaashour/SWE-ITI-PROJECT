package com.gym.backend.common.exception;

import com.gym.backend.auth.exception.*;
import jakarta.validation.ConstraintViolationException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String UNIQUE_VIOLATION = "23505";

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : "Invalid value",
                        (first, second) -> first + "; " + second,
                        LinkedHashMap::new));
        ApiError body = ApiError.of(status, "Request validation failed", path(request), fieldErrors);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ApiError body = ApiError.of(status,
                "Request body is invalid. Check the JSON, numbers, dates (yyyy-MM-dd) and allowed values",
                path(request), null);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        Map<String, String> fieldErrors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        violation -> violation.getMessage(),
                        (first, second) -> first + "; " + second,
                        LinkedHashMap::new));
        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST, "Request validation failed", path(request), fieldErrors);
        return handleExceptionInternal(ex, body, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<Object> handleDuplicateEmail(DuplicateEmailException ex, WebRequest request) {
        return respond(ex, HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(EmailNotFoundException.class)
    public ResponseEntity<Object> handleEmailNotFound(EmailNotFoundException ex, WebRequest request) {
        return respond(ex, HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Object> handleInvalidCredentials(InvalidCredentialsException ex, WebRequest request) {
        return respond(ex, HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidCurrentPasswordException.class)
    public ResponseEntity<Object> handleInvalidCurrentPassword(InvalidCurrentPasswordException ex, WebRequest request) {
        return respond(ex, HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(SameNewPasswordException.class)
    public ResponseEntity<Object> handleSameNewPassword(SameNewPasswordException ex, WebRequest request) {
        return respond(ex, HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidPasswordResetTokenException.class)
    public ResponseEntity<Object> handleInvalidResetToken(InvalidPasswordResetTokenException ex, WebRequest request) {
        return respond(ex, HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrity(DataIntegrityViolationException ex, WebRequest request) {
        boolean duplicate = NestedExceptionUtils.getMostSpecificCause(ex) instanceof SQLException sql
                && UNIQUE_VIOLATION.equals(sql.getSQLState());
        return duplicate
                ? respond(ex, HttpStatus.CONFLICT, "A record with this value already exists", request)
                : handleUnexpected(ex, request);
    }

    // Let Spring Security turn these into 401 or 403, not the catch-all below.
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public void passToSecurity(RuntimeException ex) {
        throw ex;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        return respond(ex, HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", request);
    }

    // Every error response goes through here.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            logger.error("Request failed: " + path(request), ex);
        }
        if (!(body instanceof ApiError)) {
            ProblemDetail problem = body instanceof ProblemDetail detail ? detail
                    : ex instanceof ErrorResponse error ? error.getBody()
                    : null;
            body = ApiError.of(status, problem != null ? problem.getDetail() : null, path(request), null);
        }
        return super.handleExceptionInternal(ex, body, headers, status, request);
    }

    private ResponseEntity<Object> respond(Exception ex, HttpStatus status, String message, WebRequest request) {
        ApiError body = ApiError.of(status, message, path(request), null);
        return handleExceptionInternal(ex, body, new HttpHeaders(), status, request);
    }

    private String path(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}

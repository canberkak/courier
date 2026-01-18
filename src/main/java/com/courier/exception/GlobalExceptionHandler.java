package com.courier.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        log.error(ex.getMessage(), ex);

        var response = ErrorResponse.builder()
                .code(HttpStatus.INTERNAL_SERVER_ERROR.name())
                .message(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .build();
        return ResponseEntity.internalServerError().body(response);
    }

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<ErrorResponse> handleServiceException(ServiceException ex) {
        log.warn(ex.getMessage());

        var errorType = ex.getErrorType();
        var response = ErrorResponse.builder()
                .code(errorType.getCode())
                .message(ex.getMessage())
                .build();

        return ResponseEntity.status(errorType.getStatus()).body(response);
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            BindException.class,
            ConstraintViolationException.class
    })
    public ResponseEntity<ErrorResponse> handleValidationErrors(Exception ex, HttpServletRequest request) {
        log.warn("Validation failed at {} {} -> {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        List<ErrorResponse.FieldError> fieldErrors = switch (ex) {
            case MethodArgumentNotValidException e -> e.getBindingResult().getFieldErrors().stream()
                    .map(error -> new ErrorResponse.FieldError(
                            error.getField(),
                            error.getDefaultMessage(),
                            error.getRejectedValue()))
                    .toList();
            case BindException e -> e.getBindingResult().getFieldErrors().stream()
                    .map(error -> new ErrorResponse.FieldError(
                            error.getField(),
                            error.getDefaultMessage(),
                            error.getRejectedValue()))
                    .toList();
            case ConstraintViolationException e -> e.getConstraintViolations().stream()
                    .map(v -> new ErrorResponse.FieldError(
                            v.getPropertyPath().toString(),
                            v.getMessage(),
                            v.getInvalidValue()))
                    .toList();
            default -> List.of();
        };

        var response = ErrorResponse.builder()
                .code(HttpStatus.BAD_REQUEST.name())
                .message(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .fieldErrors(fieldErrors)
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            ServletRequestBindingException.class,
            MethodArgumentTypeMismatchException.class,
            ConversionFailedException.class,
            NoHandlerFoundException.class,
            NoResourceFoundException.class,
            HttpRequestMethodNotSupportedException.class,
            HttpMediaTypeNotAcceptableException.class,
            HttpMediaTypeNotSupportedException.class
    })
    public ResponseEntity<ErrorResponse> handleFrameworkErrors(Exception ex, HttpServletRequest request) {
        var status = switch (ex) {
            case NoHandlerFoundException _, NoResourceFoundException _ -> HttpStatus.NOT_FOUND;
            case HttpRequestMethodNotSupportedException _ -> HttpStatus.METHOD_NOT_ALLOWED;
            case HttpMediaTypeNotAcceptableException _ -> HttpStatus.NOT_ACCEPTABLE;
            case HttpMediaTypeNotSupportedException _ -> HttpStatus.UNSUPPORTED_MEDIA_TYPE;
            default -> HttpStatus.BAD_REQUEST;
        };

        log.warn("Exception: {} {} -> {} {}", request.getMethod(), request.getRequestURI(), status, ex.getMessage());

        var response = ErrorResponse.builder()
                .code(status.name())
                .message(ex.getMessage() != null ? ex.getMessage() : status.getReasonPhrase())
                .build();

        return ResponseEntity.status(status).body(response);
    }
}

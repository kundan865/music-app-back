package com.kundan.music_app.exception;

import com.kundan.music_app.response.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> handleMaxSizeException(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request) {

        ApiError apiError = new ApiError();
        apiError.setMessage("File too large! Please upload a smaller audio file.");
        apiError.setStatus(HttpStatus.PAYLOAD_TOO_LARGE);
        apiError.setError("File Size Exceeded");
        apiError.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(apiError);
    }

    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            jakarta.validation.ConstraintViolationException ex,
            HttpServletRequest request) {

        String message = ex.getConstraintViolations()
                .stream()
                .map(v -> v.getMessage())
                .findFirst()
                .orElse("Validation failed");

        ApiError apiError = new ApiError();
        apiError.setMessage(message);
        apiError.setStatus(HttpStatus.BAD_REQUEST);
        apiError.setError("Validation Error");
        apiError.setPath(request.getRequestURI());

        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(org.springframework.transaction.TransactionSystemException.class)
    public ResponseEntity<ApiError> handleTransactionException(
            org.springframework.transaction.TransactionSystemException ex,
            HttpServletRequest request) {

        Throwable cause = ex.getRootCause();

        String message = "Transaction failed";

        if (cause instanceof jakarta.validation.ConstraintViolationException violationEx) {
            message = violationEx.getConstraintViolations()
                    .stream()
                    .map(v -> v.getMessage())
                    .findFirst()
                    .orElse("Validation failed");
        }

        ApiError apiError = new ApiError();
        apiError.setMessage(message);
        apiError.setStatus(HttpStatus.BAD_REQUEST);
        apiError.setError("Validation Error");
        apiError.setPath(request.getRequestURI());

        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiError> handleRuntimeException(
            RuntimeException ex, HttpServletRequest request) {

        ApiError apiError = new ApiError();
        apiError.setMessage(ex.getMessage());
        apiError.setStatus(HttpStatus.BAD_REQUEST);
        apiError.setError("Runtime Error");
        apiError.setPath(request.getRequestURI());

        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFoundException(
            ResourceNotFoundException ex, HttpServletRequest request) {

        ApiError apiError = new ApiError();
        apiError.setMessage(ex.getMessage());
        apiError.setStatus(HttpStatus.NOT_FOUND);
        apiError.setError("Not Found");
        apiError.setPath(request.getRequestURI());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
    }
}

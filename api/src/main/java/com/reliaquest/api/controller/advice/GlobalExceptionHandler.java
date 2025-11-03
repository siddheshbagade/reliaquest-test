package com.reliaquest.api.controller.advice;

import com.reliaquest.api.constant.ErrorCode;
import com.reliaquest.api.exception.InvalidServerResponseException;
import com.reliaquest.api.exception.ThirdPartyApiException;
import com.reliaquest.api.exception.ValidationException;
import com.reliaquest.api.model.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        log.warn("Validation failed for request {}: {}", request.getRequestURI(), ex.getMessage());
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));

        ApiResponse apiResponse = ApiResponse.builder()
                .success(false)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .errors(ApiResponse.Error.builder()
                        .code(ErrorCode.VALIDATION_ERROR.name())
                        .error(fieldErrors)
                        .build())
                .message("Invalid input data")
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
    }

    @ExceptionHandler(ThirdPartyApiException.class)
    public ResponseEntity<ApiResponse> handleThirdPartyApiException(
            ThirdPartyApiException ex, HttpServletRequest request) {

        log.error("Third party API error on {}: {}", request.getRequestURI(), ex.getMessage());

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("statusCode", ex.getStatusCode().value());
        errorDetails.put("responseBody", ex.getResponseBody());

        ApiResponse apiResponse = ApiResponse.builder()
                .success(false)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .errors(ApiResponse.Error.builder()
                        .code(ErrorCode.THIRD_PARTY_API_ERROR.name())
                        .error(errorDetails)
                        .build())
                .message(ex.getMessage())
                .build();

        return ResponseEntity.status(ex.getStatusCode()).body(apiResponse);
    }

    @ExceptionHandler(InvalidServerResponseException.class)
    public ResponseEntity<ApiResponse> handleInvalidServerResponseException(
            InvalidServerResponseException ex, HttpServletRequest request) {

        log.error("Invalid server response on {}: {}", request.getRequestURI(), ex.getMessage());

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("missingFields", ex.getMissingFields());

        ApiResponse apiResponse = ApiResponse.builder()
                .success(false)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .errors(ApiResponse.Error.builder()
                        .code(ErrorCode.INVALID_SERVER_RESPONSE.name())
                        .error(errorDetails)
                        .build())
                .message(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(apiResponse);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse> handleValidationException(
            ValidationException ex, HttpServletRequest request) {

        log.warn("Manual validation failed for request {}: {}", request.getRequestURI(), ex.getMessage());

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("fieldErrors", ex.getFieldErrors());

        ApiResponse apiResponse = ApiResponse.builder()
                .success(false)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .errors(ApiResponse.Error.builder()
                        .code(ErrorCode.MANUAL_VALIDATION_ERROR.name())
                        .error(errorDetails)
                        .build())
                .message(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleGenericException(Exception ex, HttpServletRequest request) {

        log.error("Unhandled exception on {}", request.getRequestURI(), ex);
        ApiResponse apiResponse = ApiResponse.builder()
                .success(false)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .errors(ApiResponse.Error.builder()
                        .code(ErrorCode.INTERNAL_SERVER_ERROR.name())
                        .build())
                .message("Something went wrong")
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponse);
    }
}

package com.reliaquest.api.client;

import com.reliaquest.api.exception.InvalidServerResponseException;
import com.reliaquest.api.exception.ThirdPartyApiException;
import com.reliaquest.api.model.request.CreateEmployeeRequest;
import com.reliaquest.api.model.request.DeleteEmployeeRequest;
import com.reliaquest.api.model.response.server.ServerEmployee;
import com.reliaquest.api.model.response.server.ServerResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmployeeClient {

    private final RestClient employeeRestClient;
    private final Validator validator;

    public List<ServerEmployee> fetchAll() {
        log.info("[Client] GET / - fetch all employees");
        try {
            ResponseEntity<ServerResponse<List<ServerEmployee>>> response = employeeRestClient
                    .get()
                    .retrieve()
                    .toEntity(new ParameterizedTypeReference<ServerResponse<List<ServerEmployee>>>() {});

            ServerResponse<List<ServerEmployee>> body = requireBody(response);
            validateResponse(body);

            List<ServerEmployee> employees = body.getData();
            if (employees != null) {
                validateEmployeeList(employees);
                log.debug("[Client] fetched {} employees", employees.size());
                return employees;
            }
            return List.of();
        } catch (Exception ex) {
            throw handleThirdPartyException(ex);
        }
    }

    public Optional<ServerEmployee> fetchById(UUID id) {
        log.info("[Client] GET /{} - fetch employee by id", id);
        try {
            ResponseEntity<ServerResponse<ServerEmployee>> response = employeeRestClient
                    .get()
                    .uri("/{id}", id)
                    .retrieve()
                    .toEntity(new ParameterizedTypeReference<ServerResponse<ServerEmployee>>() {});

            ServerResponse<ServerEmployee> body = requireBody(response);
            validateResponse(body);

            ServerEmployee data = body.getData();
            validateEmployee(data);
            return Optional.of(data);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                log.warn("[Client] employee not found: {}", id);
                return Optional.empty();
            }
            throw handleThirdPartyException(ex);
        } catch (RestClientException ex) {
            throw handleThirdPartyException(ex);
        }
    }

    public ServerEmployee create(CreateEmployeeRequest input) {
        log.info("[Client] POST / - create employee: {}", input.getName());
        try {
            ResponseEntity<ServerResponse<ServerEmployee>> response = employeeRestClient
                    .post()
                    .body(input)
                    .retrieve()
                    .toEntity(new ParameterizedTypeReference<ServerResponse<ServerEmployee>>() {});

            ServerResponse<ServerEmployee> body = requireBody(response);
            validateResponse(body);

            ServerEmployee data = body.getData();
            validateEmployee(data);
            return data;
        } catch (Exception ex) {
            throw handleThirdPartyException(ex);
        }
    }

    public boolean deleteByName(DeleteEmployeeRequest deleteEmployeeRequest) {
        log.info("[Client] DELETE /{} - delete by name", deleteEmployeeRequest.getName());
        try {
            ResponseEntity<ServerResponse<Boolean>> response = employeeRestClient
                    .method(HttpMethod.DELETE)
                    .body(deleteEmployeeRequest)
                    .retrieve()
                    .toEntity(new ParameterizedTypeReference<ServerResponse<Boolean>>() {});

            ServerResponse<Boolean> body = requireBody(response);
            validateResponse(body);

            Boolean success = body.getData();
            log.debug("[Client] delete result for '{}': {}", deleteEmployeeRequest.getName(), success);
            return success != null && success;
        } catch (Exception ex) {
            throw handleThirdPartyException(ex);
        }
    }

    private <T> ServerResponse<T> requireBody(ResponseEntity<ServerResponse<T>> response) {
        if (response.getBody() == null) {
            throw new InvalidServerResponseException("Server response body is null", Set.of("body"));
        }
        return response.getBody();
    }

    private <T> void validateResponse(ServerResponse<T> response) {
        Set<ConstraintViolation<ServerResponse<T>>> violations = validator.validate(response);
        if (!violations.isEmpty()) {
            Set<String> missingFields = violations.stream()
                    .map(v -> v.getPropertyPath().toString())
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            throw new InvalidServerResponseException(
                    "Server response validation failed: missing or invalid fields", missingFields);
        }
    }

    private void validateEmployee(ServerEmployee employee) {
        if (employee == null) {
            throw new InvalidServerResponseException("Server response employee data is null", Set.of("employee"));
        }
        Set<ConstraintViolation<ServerEmployee>> violations = validator.validate(employee);
        if (!violations.isEmpty()) {
            Set<String> missingFields = violations.stream()
                    .map(v -> {
                        String path = v.getPropertyPath().toString();
                        // Map property path to JSON field name
                        return switch (path) {
                            case "employeeName" -> "employee_name";
                            case "employeeSalary" -> "employee_salary";
                            case "employeeAge" -> "employee_age";
                            case "employeeTitle" -> "employee_title";
                            case "employeeEmail" -> "employee_email";
                            default -> path;
                        };
                    })
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            throw new InvalidServerResponseException(
                    "Server employee data validation failed: missing or invalid fields", missingFields);
        }
    }

    private void validateEmployeeList(List<ServerEmployee> employees) {
        for (ServerEmployee employee : employees) validateEmployee(employee);
    }

    private ThirdPartyApiException handleThirdPartyException(Exception ex) {
        // Handle RestClientResponseException (HTTP errors with response)
        if (ex instanceof RestClientResponseException rcex) {
            return handleHttpError(rcex);
        }
        
        // Handle ResourceAccessException (connection, timeout issues)
        if (ex instanceof ResourceAccessException) {
            return handleConnectionError(ex);
        }
        
        // Handle RestClientException (general client errors)
        if (ex instanceof RestClientException) {
            return handleClientError(ex);
        }
        
        // Fallback for any other exception
        log.error("[Client] Unexpected third party API error: {}", ex.getMessage());
        return new ThirdPartyApiException(
                "Unexpected error communicating with employee server: " + ex.getMessage(),
                HttpStatusCode.valueOf(500),
                null,
                ex);
    }

    private ThirdPartyApiException handleHttpError(RestClientResponseException ex) {
        HttpStatusCode statusCode = ex.getStatusCode();
        int statusValue = statusCode.value();

        if (statusValue >= 400 && statusValue < 500) {
            log.error("[Client] 4xx error from third party API: {} - {}", statusCode, ex.getResponseBodyAsString());
            return new ThirdPartyApiException(
                    String.format("Third party API returned client error: %s", statusCode),
                    statusCode,
                    ex.getResponseBodyAsString(),
                    ex);
        }
        log.error("[Client] 5xx error from third party API: {} - {}", statusCode, ex.getResponseBodyAsString());
        return new ThirdPartyApiException(
                String.format("Third party API returned server error: %s", statusCode),
                statusCode,
                ex.getResponseBodyAsString(),
                ex);
    }

    private ThirdPartyApiException handleConnectionError(Exception ex) {
        String message = ex.getMessage();
        Throwable cause = ex.getCause();
        
        // Check for specific connection issues
        if (cause instanceof SocketTimeoutException) {
            log.error("[Client] Connection timeout: {}", message);
            return new ThirdPartyApiException(
                    "Connection to employee server timed out. Please try again later.",
                    HttpStatusCode.valueOf(504),
                    null,
                    ex);
        }
        
        if (cause instanceof UnknownHostException) {
            log.error("[Client] Unknown host: {}", message);
            return new ThirdPartyApiException(
                    "Employee server host could not be resolved. Please check the server configuration.",
                    HttpStatusCode.valueOf(503),
                    null,
                    ex);
        }
        
        if (message != null && message.contains("timeout")) {
            log.error("[Client] Timeout error: {}", message);
            return new ThirdPartyApiException(
                    "Connection to employee server timed out. Please try again later.",
                    HttpStatusCode.valueOf(504),
                    null,
                    ex);
        }
        
        // Generic connection error
        log.error("[Client] Connection error: {}", message);
        return new ThirdPartyApiException(
                "Employee server is not reachable or not started. Please check if the server is running.",
                HttpStatusCode.valueOf(503),
                null,
                ex);
    }

    private ThirdPartyApiException handleClientError(Exception ex) {
        log.error("[Client] Client error: {}", ex.getMessage());
        return new ThirdPartyApiException(
                "Error communicating with employee server: " + ex.getMessage(),
                HttpStatusCode.valueOf(502),
                null,
                ex);
    }
}

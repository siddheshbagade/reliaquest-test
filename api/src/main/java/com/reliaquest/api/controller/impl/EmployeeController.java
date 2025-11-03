package com.reliaquest.api.controller.impl;

import com.reliaquest.api.controller.IEmployeeController;
import com.reliaquest.api.exception.ValidationException;
import com.reliaquest.api.mapper.EmployeeResponseMapper;
import com.reliaquest.api.model.internal.Employee;
import com.reliaquest.api.model.request.CreateEmployeeRequest;
import com.reliaquest.api.model.response.EmployeeResponse;
import com.reliaquest.api.service.EmployeeService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
@Slf4j
public class EmployeeController implements IEmployeeController<EmployeeResponse, CreateEmployeeRequest> {

    private final EmployeeService employeeService;
    private final EmployeeResponseMapper employeeResponseMapper;
    private final Validator validator;

    //Spring webflux will better in terms of scalability due to non-blocking threads.
    // due to restriction on controller interface modification cant go with webflux.
    @Override
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        log.info("Fetching all employees");
        List<Employee> employees = employeeService.getAll();
        List<EmployeeResponse> employeeResponses = employeeResponseMapper.toResponseList(employees);
        return ResponseEntity.ok(employeeResponses);
    }

    @Override
    public ResponseEntity<List<EmployeeResponse>> getEmployeesByNameSearch(String searchString) {
        log.info("Searching employees by name fragment: {}", searchString);
        validateSearchString(searchString);
        List<Employee> results = employeeService.searchByName(searchString);
        List<EmployeeResponse> employeeResponses = employeeResponseMapper.toResponseList(results);
        return ResponseEntity.ok(employeeResponses);
    }

    @Override
    public ResponseEntity<EmployeeResponse> getEmployeeById(String id) {
        log.info("Fetching employee by id: {}", id);
        UUID uuid = validateAndParseUUID(id);
        return employeeService
                .findById(uuid)
                .map(employee -> {
                    EmployeeResponse employeeResponse = employeeResponseMapper.toResponse(employee);
                    return ResponseEntity.ok(employeeResponse);
                })
                .orElseGet(() -> {
                    log.warn("Employee not found with id: {}", id);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
                });
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        log.info("Computing highest salary across employees");
        Integer highest = employeeService.getHighestSalary();
        return ResponseEntity.ok(highest);
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top ten highest earning employee names");
        List<String> names = employeeService.getTopTenHighestEarningEmployeeNames();
        return ResponseEntity.ok(names);
    }

    @Override
    public ResponseEntity<EmployeeResponse> createEmployee(CreateEmployeeRequest employeeInput) {
        log.info("Creating employee with name: {}", employeeInput != null ? employeeInput.getName() : "null");
        validateRequest(employeeInput);
        Employee created = employeeService.create(employeeInput);
        EmployeeResponse employeeResponse = employeeResponseMapper.toResponse(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeResponse);
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        log.info("Deleting employee by name (contract-mapped from id): {}", id);
        UUID uuid = validateAndParseUUID(id);
        boolean deleted = employeeService.deleteById(uuid);
        if (deleted) {
            return ResponseEntity.ok(id);
        }
        log.warn("Employee not found for deletion: {}", id);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    //Manual Validation as Annotation based validation cant perform due to restriction on controller interface modification
    private void validateRequest(CreateEmployeeRequest request) {
        if (request == null) {
            Map<String, String> fieldErrors = new LinkedHashMap<>();
            fieldErrors.put("request", "Request body cannot be null");
            throw new ValidationException("Invalid employee data", fieldErrors);
        }
        Set<ConstraintViolation<CreateEmployeeRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            Map<String, String> fieldErrors = new LinkedHashMap<>();
            violations.forEach(violation -> 
                fieldErrors.put(violation.getPropertyPath().toString(), violation.getMessage())
            );
            throw new ValidationException("Invalid employee data", fieldErrors);
        }
    }

    private void validateSearchString(String searchString) {
        if (searchString == null || searchString.trim().isEmpty()) {
            Map<String, String> fieldErrors = new LinkedHashMap<>();
            fieldErrors.put("searchString", "Search string cannot be null or empty");
            throw new ValidationException("Invalid search parameter", fieldErrors);
        }
    }

    private UUID validateAndParseUUID(String id) {
        if (id == null || id.trim().isEmpty()) {
            Map<String, String> fieldErrors = new LinkedHashMap<>();
            fieldErrors.put("id", "ID cannot be null or empty");
            throw new ValidationException("Invalid ID parameter", fieldErrors);
        }
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            Map<String, String> fieldErrors = new LinkedHashMap<>();
            fieldErrors.put("id", "Invalid UUID format: " + id);
            throw new ValidationException("Invalid UUID format", fieldErrors);
        }
    }
}

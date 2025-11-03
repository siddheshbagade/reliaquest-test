package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeClient;
import com.reliaquest.api.mapper.ServerApiMapper;
import com.reliaquest.api.model.internal.Employee;
import com.reliaquest.api.model.request.CreateEmployeeRequest;
import com.reliaquest.api.model.response.server.ServerEmployee;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeClient employeeClient;
    private final ServerApiMapper serverApiMapper;

    // We can catch the all employee data considering any other APIs are not updating the mock employee data
    public List<Employee> getAll() {
        log.info("Calling client for all employees");
        List<ServerEmployee> serverEmployees = employeeClient.fetchAll();
        return serverApiMapper.toInternalList(serverEmployees);
    }

    public List<Employee> searchByName(String searchString) {
        final String normalized = searchString.trim().toLowerCase();
        log.info("Searching employees by normalized fragment: {}", normalized);
        return getAll().stream()
                .filter(e -> e.getName() != null && e.getName().toLowerCase().contains(normalized))
                .collect(Collectors.toList());
    }

    public Optional<Employee> findById(UUID uuid) {
        log.info("Calling client for employee by id: {}", uuid);
        return employeeClient.fetchById(uuid).map(serverApiMapper::toInternal);
    }

    public Integer getHighestSalary() {
        log.info("Computing highest salary from employee list");
        return getAll().stream()
                .map(Employee::getSalary)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0);
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Computing top ten highest earning employees");
        return getAll().stream()
                .sorted(Comparator.comparing(Employee::getSalary, Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .limit(10)
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    public Employee create(CreateEmployeeRequest input) {
        log.info("Calling client to create employee: {}", input.getName());
        ServerEmployee serverEmployee = employeeClient.create(input);
        return serverApiMapper.toInternal(serverEmployee);
    }

    public boolean deleteById(UUID id) {
        log.info("Calling client to delete employee by id: {}", id);
        return getAll().stream()
                .filter(employee -> employee.getId().equals(id))
                .findAny()
                .map(employee -> employeeClient.deleteByName(serverApiMapper.toDeleteRequest(employee.getName())))
                .orElse(false);
    }
}

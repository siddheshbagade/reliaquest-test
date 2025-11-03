package com.reliaquest.api.mapper;

import com.reliaquest.api.model.internal.Employee;
import com.reliaquest.api.model.response.EmployeeResponse;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class EmployeeResponseMapper {

    public EmployeeResponse toResponse(Employee employee) {
        if (employee == null) {
            return null;
        }
        return EmployeeResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .salary(employee.getSalary())
                .age(employee.getAge())
                .title(employee.getTitle())
                .email(employee.getEmail())
                .build();
    }

    public List<EmployeeResponse> toResponseList(List<Employee> employees) {
        if (employees == null) {
            return List.of();
        }
        return employees.stream().map(this::toResponse).collect(Collectors.toList());
    }
}

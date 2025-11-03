package com.reliaquest.api.mapper;

import com.reliaquest.api.model.internal.Employee;
import com.reliaquest.api.model.request.DeleteEmployeeRequest;
import com.reliaquest.api.model.response.server.ServerEmployee;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ServerApiMapper {

    public Employee toInternal(ServerEmployee serverEmployee) {
        if (serverEmployee == null) {
            return null;
        }
        return Employee.builder()
                .id(serverEmployee.getId())
                .name(serverEmployee.getEmployeeName())
                .salary(serverEmployee.getEmployeeSalary())
                .age(serverEmployee.getEmployeeAge())
                .title(serverEmployee.getEmployeeTitle())
                .email(serverEmployee.getEmployeeEmail())
                .build();
    }

    public List<Employee> toInternalList(List<ServerEmployee> serverEmployees) {
        if (serverEmployees == null) {
            return List.of();
        }
        return serverEmployees.stream().map(this::toInternal).collect(Collectors.toList());
    }

    public DeleteEmployeeRequest toDeleteRequest(String name) {
        return DeleteEmployeeRequest.builder()
                .name(name)
                .build();
    }
}

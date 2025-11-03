package com.reliaquest.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.controller.impl.EmployeeController;
import com.reliaquest.api.mapper.EmployeeResponseMapper;
import com.reliaquest.api.model.internal.Employee;
import com.reliaquest.api.model.request.CreateEmployeeRequest;
import com.reliaquest.api.model.response.EmployeeResponse;
import com.reliaquest.api.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private EmployeeResponseMapper employeeResponseMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllEmployees() throws Exception {
        Employee e = new Employee();
        e.setId(UUID.randomUUID());
        e.setName("John");
        EmployeeResponse r = new EmployeeResponse();
        r.setName("John");

        when(employeeService.getAll()).thenReturn(List.of(e));
        when(employeeResponseMapper.toResponseList(anyList())).thenReturn(List.of(r));

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John"));
    }

    @Test
    void getEmployeesByNameSearch() throws Exception {
        Employee e = new Employee();
        e.setName("John");
        EmployeeResponse r = new EmployeeResponse();
        r.setName("John");
        when(employeeService.searchByName("John")).thenReturn(List.of(e));
        when(employeeResponseMapper.toResponseList(anyList())).thenReturn(List.of(r));

        mockMvc.perform(get("/api/v1/employee/search/John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John"));
    }

    @Test
    void getEmployeesByNameSearch_Invalid() throws Exception {
        mockMvc.perform(get("/api/v1/employee/search/ "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getEmployeeById_Found() throws Exception {
        UUID id = UUID.randomUUID();
        Employee e = new Employee();
        e.setId(id);
        e.setName("John");
        EmployeeResponse r = new EmployeeResponse();
        r.setName("John");

        when(employeeService.findById(id)).thenReturn(Optional.of(e));
        when(employeeResponseMapper.toResponse(any(Employee.class))).thenReturn(r);

        mockMvc.perform(get("/api/v1/employee/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    void getEmployeeByIdValidation() throws Exception {

        mockMvc.perform(get("/api/v1/employee/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getEmployeeById_NotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(employeeService.findById(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/employee/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getHighestSalaryOfEmployees() throws Exception {
        when(employeeService.getHighestSalary()).thenReturn(80000);

        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().string("80000"));
    }

    @Test
    void getTopTenHighestEarningEmployeeNames() throws Exception {
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(List.of("John", "Jane"));

        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("John"));
    }

    @Test
    void createEmployee() throws Exception {
        CreateEmployeeRequest req = new CreateEmployeeRequest();
        req.setName("John");
        req.setSalary(70000);
        req.setAge(30);
        req.setTitle("Mr");

        Employee e = new Employee();
        e.setName("John");
        EmployeeResponse r = new EmployeeResponse();
        r.setName("John");

        when(employeeService.create(any(CreateEmployeeRequest.class))).thenReturn(e);
        when(employeeResponseMapper.toResponse(any(Employee.class))).thenReturn(r);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    void createEmployeeValidationTest() throws Exception {
        CreateEmployeeRequest req = new CreateEmployeeRequest();
        req.setName("John");
        req.setSalary(70000);

        Employee e = new Employee();
        e.setName("John");
        EmployeeResponse r = new EmployeeResponse();
        r.setName("John");

        when(employeeService.create(any(CreateEmployeeRequest.class))).thenReturn(e);
        when(employeeResponseMapper.toResponse(any(Employee.class))).thenReturn(r);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteEmployeeById_Success() throws Exception {
        UUID id = UUID.randomUUID();
        when(employeeService.deleteById(any(UUID.class))).thenReturn(true);

        mockMvc.perform(delete("/api/v1/employee/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(id.toString()));
    }

    @Test
    void deleteEmployeeById_NotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(employeeService.deleteById(any(UUID.class))).thenReturn(false);

        mockMvc.perform(delete("/api/v1/employee/" + id))
                .andExpect(status().isNotFound());
    }
}

package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeClient;
import com.reliaquest.api.mapper.ServerApiMapper;
import com.reliaquest.api.model.internal.Employee;
import com.reliaquest.api.model.request.CreateEmployeeRequest;
import com.reliaquest.api.model.response.server.ServerEmployee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock EmployeeClient employeeClient;
    @Mock ServerApiMapper serverApiMapper;
    @InjectMocks EmployeeService employeeService;

    private List<Employee> employees;

    @BeforeEach
    void setUp() {

        employees = List.of(
                new Employee(UUID.randomUUID(), "Alice", 5000, 28, "Engineer", "alice@example.com"),
                new Employee(UUID.randomUUID(), "Bob", 7000, 32, "Manager", "bob@example.com"),
                new Employee(UUID.randomUUID(), "Charlie", 6000, 26, "Developer", "charlie@example.com"),
                new Employee(UUID.randomUUID(), "David", null, 30, "Intern", "david@example.com"),
                new Employee(UUID.randomUUID(), "Eve", 9000, 35, "Director", "eve@example.com")
        );
    }

    @Test
    void getAll_returnsMappedList() {
        List<ServerEmployee> mockServer = List.of(new ServerEmployee());
        List<Employee> mapped = List.of(new Employee());
        when(employeeClient.fetchAll()).thenReturn(mockServer);
        when(serverApiMapper.toInternalList(mockServer)).thenReturn(mapped);
        assertEquals(mapped, employeeService.getAll());
    }

    @Test
    void getAll_returnsEmpty_whenNoData() {
        when(employeeClient.fetchAll()).thenReturn(List.of());
        when(serverApiMapper.toInternalList(List.of())).thenReturn(List.of());
        assertTrue(employeeService.getAll().isEmpty());
    }

    @Test
    void findById_returnsMappedEmployee_whenFound() {
        UUID id = UUID.randomUUID();
        ServerEmployee srvEmp = new ServerEmployee();
        Employee mapped = new Employee();
        when(employeeClient.fetchById(id)).thenReturn(Optional.of(srvEmp));
        when(serverApiMapper.toInternal(srvEmp)).thenReturn(mapped);
        assertTrue(employeeService.findById(id).isPresent());
    }
    @Test
    void findById_returnsEmpty_whenNotFound() {
        UUID id = UUID.randomUUID();
        when(employeeClient.fetchById(id)).thenReturn(Optional.empty());
        assertTrue(employeeService.findById(id).isEmpty());
    }
    @Test
    void create_mapsAndReturnsEmployee() {
        CreateEmployeeRequest req = CreateEmployeeRequest.builder().name("n").build();
        ServerEmployee serverEmployee = new ServerEmployee();
        Employee mapped = new Employee();
        when(employeeClient.create(req)).thenReturn(serverEmployee);
        when(serverApiMapper.toInternal(serverEmployee)).thenReturn(mapped);
        assertEquals(mapped, employeeService.create(req));
    }
    @Test
    void deleteById_returnsTrue_whenPresent() {
        UUID id = UUID.randomUUID();
        Employee emp = Employee.builder().id(id).name("n").build();
        when(employeeClient.fetchAll()).thenReturn(List.of());
        when(serverApiMapper.toInternalList(anyList())).thenReturn(List.of(emp));
        when(employeeClient.deleteByName(any())).thenReturn(true);
        assertTrue(employeeService.deleteById(id));
    }
    @Test
    void deleteById_returnsFalse_whenAbsent() {
        UUID id = UUID.randomUUID();
        when(employeeClient.fetchAll()).thenReturn(List.of());
        when(serverApiMapper.toInternalList(anyList())).thenReturn(List.of());
        assertFalse(employeeService.deleteById(id));
    }
    @Test
    void searchByName_isCaseInsensitive_andReturnsMatch() {
        Employee emp = Employee.builder().name("Alpha Test").build();
        when(employeeClient.fetchAll()).thenReturn(List.of());
        when(serverApiMapper.toInternalList(anyList())).thenReturn(List.of(emp));
        List<Employee> result = employeeService.searchByName("alpha");
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetHighestSalary() {
        when(employeeService.getAll()).thenReturn(employees);
        Integer highest = employeeService.getHighestSalary();
        assertEquals(9000, highest);
    }

    @Test
    void testGetHighestSalaryWithEmptyList() {
        when(employeeService.getAll()).thenReturn(List.of());
        Integer highest = employeeService.getHighestSalary();
        assertEquals(0, highest);
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        when(employeeService.getAll()).thenReturn(employees);
        List<String> topNames = employeeService.getTopTenHighestEarningEmployeeNames();
        assertEquals(List.of("David", "Eve", "Bob", "Charlie", "Alice"), topNames);
        assertEquals(5, topNames.size());
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNamesLimit() {
        List<Employee> manyEmployees =
                java.util.stream.IntStream.range(1, 16)
                        .mapToObj(i -> new Employee(
                                UUID.randomUUID(),
                                "Emp" + i,
                                i * 1000,
                                25 + (i % 5),
                                "Title" + i,
                                "emp" + i + "@example.com"))
                        .toList();

        when(employeeService.getAll()).thenReturn(manyEmployees);
        List<String> topNames = employeeService.getTopTenHighestEarningEmployeeNames();

        assertEquals(10, topNames.size());
        assertEquals("Emp15", topNames.get(0));
        assertEquals("Emp6", topNames.get(9));
    }
}

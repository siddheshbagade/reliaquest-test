package com.reliaquest.api.mapper;

import com.reliaquest.api.model.internal.Employee;
import com.reliaquest.api.model.response.EmployeeResponse;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class EmployeeResponseMapperTest {
    EmployeeResponseMapper mapper = new EmployeeResponseMapper();

    @Test
    void toResponse_mapsAllFields() {
        UUID id = UUID.randomUUID();
        Employee emp = Employee.builder()
                .id(id)
                .name("Jill")
                .salary(90000)
                .age(31)
                .title("CTO")
                .email("jill@corp.com")
                .build();
        EmployeeResponse er = mapper.toResponse(emp);
        assertNotNull(er);
        assertEquals(id, er.getId());
        assertEquals("Jill", er.getName());
        assertEquals(90000, er.getSalary());
        assertEquals(31, er.getAge());
        assertEquals("CTO", er.getTitle());
        assertEquals("jill@corp.com", er.getEmail());
    }
    @Test
    void toResponse_nullInputYieldsNull() {
        assertNull(mapper.toResponse(null));
    }
    @Test
    void toResponseList_mapsMultipleAndEmpty() {
        Employee e1 = Employee.builder().name("XX").build();
        Employee e2 = Employee.builder().name("YY").build();
        List<EmployeeResponse> results = mapper.toResponseList(List.of(e1, e2));
        assertEquals(2, results.size());
        assertEquals("XX", results.get(0).getName());
        assertEquals("YY", results.get(1).getName());
    }
    @Test
    void toResponseList_handlesNullOrEmpty() {
        assertTrue(mapper.toResponseList(null).isEmpty());
        assertTrue(mapper.toResponseList(List.of()).isEmpty());
    }
}

package com.reliaquest.api.mapper;

import com.reliaquest.api.model.internal.Employee;
import com.reliaquest.api.model.request.DeleteEmployeeRequest;
import com.reliaquest.api.model.response.server.ServerEmployee;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ServerApiMapperTest {
    final ServerApiMapper mapper = new ServerApiMapper();

    @Test
    void toInternal_mapsProperly() {
        ServerEmployee se = new ServerEmployee();
        Employee res = mapper.toInternal(se);
        assertNotNull(res);
    }
    @Test
    void toInternalList_returnsEmptyForNull() {
        assertTrue(mapper.toInternalList(null).isEmpty());
    }
    @Test
    void toInternalList_mapsList() {
        ServerEmployee s1 = new ServerEmployee();
        List<Employee> list = mapper.toInternalList(List.of(s1));
        assertNotNull(list);
        assertEquals(1, list.size());
    }
    @Test
    void toDeleteRequest_buildsRequest() {
        DeleteEmployeeRequest req = mapper.toDeleteRequest("Abc");
        assertEquals("Abc", req.getName());
    }
}

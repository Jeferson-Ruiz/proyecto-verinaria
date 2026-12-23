package com.msvc.employee;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.infraestructure.adapter.out.persistence.employee.EmployeeJpaEntity;
import com.msvc.employee.infraestructure.adapter.out.persistence.employee.EmployeeJpaRepository;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class EmployeeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeJpaRepository employeeJpaRepository;

    @Test
    @Transactional
    void getByCodeReturnsStoredEmployeeFullName() throws Exception {
        employeeJpaRepository.save(new EmployeeJpaEntity(null, "1001", "juan", "perez", "CC",
                "12345", "juan@example.com", true, false, LocalDate.of(2026, 1, 1),
                "BACHILLERATO", Set.of(WorkSpace.HEALTH)));

        ResultActions result = mockMvc.perform(get("/employee/code").param("code", "1001"));

        result.andExpect(content().string("juanperez"));
    }
}

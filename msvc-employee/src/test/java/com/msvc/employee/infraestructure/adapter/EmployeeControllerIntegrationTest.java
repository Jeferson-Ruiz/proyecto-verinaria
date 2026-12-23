package com.msvc.employee.infraestructure.adapter;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msvc.employee.domain.DocumentNumber;
import com.msvc.employee.domain.Email;
import com.msvc.employee.domain.EmployeeCode;
import com.msvc.employee.domain.NormalizedText;
import com.msvc.employee.domain.exception.EntityNotFoundException;
import com.msvc.employee.domain.models.AcademicLevel;
import com.msvc.employee.domain.models.DocumentType;
import com.msvc.employee.domain.models.Employee;
import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.domain.port.in.EmployeeUseCase;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(
    controllers = EmployeeController.class,
    excludeAutoConfiguration = {
        OAuth2ClientWebSecurityAutoConfiguration.class, 
        OAuth2ResourceServerWebSecurityAutoConfiguration.class }
    )
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerIntegrationTest {

    @MockitoBean
    private EmployeeUseCase employeeUseCase;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getByCodeReturnsEmployeeFullName() throws Exception {
        when(employeeUseCase.searchByCode("1001")).thenReturn("juanperez");
        ResultActions result = mockMvc.perform(get("/employee/code").param("code", "1001"));
        result.andExpect(content().string("juanperez"));
    }

    @Test
    void getByDocumentNumberReturnsEmployeeEmail() throws Exception {
        when(employeeUseCase.searchByDocumentNumber("12345")).thenReturn(employee());
        ResultActions result = mockMvc.perform(get("/employee/document").param("document", "12345"));
        result.andExpect(jsonPath("$.email.value").value("juan@example.com"));
    }

    @Test
    void getAllReturnsEmployees() throws Exception {
        when(employeeUseCase.searchAll()).thenReturn(List.of(employee()));
        ResultActions result = mockMvc.perform(get("/employee"));
        result.andExpect(jsonPath("$[0].code.value").value("1001"));
    }

    @Test
    void createReturnsCreatedStatus() throws Exception {
        when(employeeUseCase.create(any(Employee.class), anySet())).thenReturn(employee());
        ResultActions result = mockMvc.perform(post("/employee")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "name": "juan",
                          "lastName": "perez",
                          "documentType": "CC",
                          "documentNumber": "12345",
                          "email": "juan@example.com",
                          "systemAccess": false,
                          "academicLevel": "BACHILLERATO",
                          "workSpaceIds": []
                        }
                        """));

        result.andExpect(status().isCreated());
    }

    @Test
    void updateNameReturnsNoContent() throws Exception {
        ResultActions result = mockMvc.perform(patch("/employee/update-name/1")
                .contentType(MediaType.TEXT_PLAIN)
                .content("juan"));
        result.andExpect(status().isNoContent());
    }

    @Test
    void getByDocumentWhenNotFoundReturnsNotFound() throws Exception {
        when(employeeUseCase.searchByDocumentNumber("999"))
                .thenThrow(new EntityNotFoundException("999"));
        ResultActions result = mockMvc.perform(get("/employee/document").param("document", "999"));
        result.andExpect(status().isNotFound());
    }

    private Employee employee() {
        return new Employee(1L, new EmployeeCode("1001"), new NormalizedText("juan"),
                new NormalizedText("perez"), DocumentType.CC, new DocumentNumber("12345"),
                new Email("juan@example.com"), true, false,
                LocalDate.of(2026, 1, 1), AcademicLevel.BACHILLERATO, Set.of(WorkSpace.HEALTH));
    }
}

package com.msvc.employee.infraestructure.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.when;

import com.msvc.employee.domain.DocumentNumber;
import com.msvc.employee.domain.Email;
import com.msvc.employee.domain.EmployeeCode;
import com.msvc.employee.domain.NormalizedText;
import com.msvc.employee.domain.models.AcademicLevel;
import com.msvc.employee.domain.models.DocumentType;
import com.msvc.employee.domain.models.Employee;
import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.domain.port.in.EmployeeUseCase;
import com.msvc.employee.infraestructure.adapter.in.rest.dto.employee.EmployeeResquestDto;
import com.msvc.employee.infraestructure.adapter.in.rest.dto.employee.EmployeeResponseDto;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeUseCase employeeUseCase;

    @InjectMocks
    private EmployeeController employeeController;

    @Test
    void createReturnsCreatedStatus() {
        when(employeeUseCase.create(any(Employee.class), anySet())).thenReturn(employee());
        ResponseEntity<EmployeeResponseDto> response = employeeController.create(request());
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void createReturnsMappedEmployeeBody() {
        when(employeeUseCase.create(any(Employee.class), anySet())).thenReturn(employee());
        ResponseEntity<EmployeeResponseDto> response = employeeController.create(request());
        assertEquals("1001", response.getBody().code().value());
    }

    @Test
    void getByCodeReturnsEmployeeFullName() {
        when(employeeUseCase.searchByCode("1001")).thenReturn("juanperez");
        ResponseEntity<String> response = employeeController.getByCode("1001");
        assertEquals("juanperez", response.getBody());
    }

    @Test
    void getByDocumentNumberReturnsMappedEmployeeBody() {
        when(employeeUseCase.searchByDocumentNumber("12345")).thenReturn(employee());
        ResponseEntity<EmployeeResponseDto> response = employeeController.getByDocumentNumber("12345");
        assertEquals("juan@example.com", response.getBody().email().value());
    }

    @Test
    void updateNameReturnsNoContent() {
        ResponseEntity<Void> response = employeeController.updateName(1L, " juan ");
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    private EmployeeResquestDto request() {
        return new EmployeeResquestDto("juan", "perez", DocumentType.CC, "12345",
                "juan@example.com", false, AcademicLevel.BACHILLERATO, Set.of());
    }

    private Employee employee() {
        return new Employee(1L, new EmployeeCode("1001"), new NormalizedText("juan"),
                new NormalizedText("perez"), DocumentType.CC, new DocumentNumber("12345"),
                new Email("juan@example.com"), true, false,
                LocalDate.of(2026, 1, 1), AcademicLevel.BACHILLERATO, Set.of(WorkSpace.HEALTH));
    }
}

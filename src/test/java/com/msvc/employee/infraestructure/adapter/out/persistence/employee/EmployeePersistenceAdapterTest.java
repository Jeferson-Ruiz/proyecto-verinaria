package com.msvc.employee.infraestructure.adapter.out.persistence.employee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.msvc.employee.domain.DocumentNumber;
import com.msvc.employee.domain.Email;
import com.msvc.employee.domain.EmployeeCode;
import com.msvc.employee.domain.NormalizedText;
import com.msvc.employee.domain.models.AcademicLevel;
import com.msvc.employee.domain.models.DocumentType;
import com.msvc.employee.domain.models.Employee;
import com.msvc.employee.domain.models.WorkSpace;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeePersistenceAdapterTest {

    @Mock
    private EmployeeJpaRepository employeeJpaRepository;

    @InjectMocks
    private EmployeePersistenceAdapter employeePersistenceAdapter;

    @Test
    void saveReturnsDomainWithEmployeeFields() {
        when(employeeJpaRepository.save(any(EmployeeJpaEntity.class)))
                .thenAnswer(invocation -> invocation.<EmployeeJpaEntity>getArgument(0));
        Employee saved = employeePersistenceAdapter.save(employee());
        assertEquals("1001", saved.getCode().value());
    }

    @Test
    void saveReturnsDomainWithNullCodeWhenEmployeeHasNullCode() {
        Employee employee = employee();
        employee.setCode(null);
        when(employeeJpaRepository.save(any(EmployeeJpaEntity.class)))
                .thenAnswer(invocation -> invocation.<EmployeeJpaEntity>getArgument(0));
        Employee saved = employeePersistenceAdapter.save(employee);
        assertNull(saved.getCode());
    }

    @Test
    void findByIdReturnsEmptyWhenRepositoryIsEmpty() {
        when(employeeJpaRepository.findById(1L)).thenReturn(Optional.empty());
        Optional<Employee> result = employeePersistenceAdapter.findById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void findByIdMapsEntityCodeToDomain() {
        when(employeeJpaRepository.findById(1L)).thenReturn(Optional.of(entity()));
        Optional<Employee> result = employeePersistenceAdapter.findById(1L);
        assertEquals("1001", result.orElseThrow().getCode().value());
    }

    @Test
    void findByCodeReturnsEmployeeWithRequestedCode() {
        when(employeeJpaRepository.findByCode("1001")).thenReturn(Optional.of(entity()));
        Employee employee = employeePersistenceAdapter.findByCode("1001").orElseThrow();
        assertEquals("1001", employee.getCode().value());
    }

    @Test
    void findByIdentificationNumberReturnsEmployee() {
        when(employeeJpaRepository.findByDocumentNumber("12345")).thenReturn(Optional.of(entity()));
        Employee employee = employeePersistenceAdapter.findByIdentificationNumber("12345").orElseThrow();
        assertEquals("juan@example.com", employee.getEmail().value());
    }

    @Test
    void findAllMapsEntitiesToDomain() {
        when(employeeJpaRepository.findAll()).thenReturn(List.of(entity()));
        List<Employee> employees = employeePersistenceAdapter.findAll();
        assertEquals("1001", employees.get(0).getCode().value());
    }

    @Test
    void findAllByWorkSpaceMapsEntitiesToDomain() {
        when(employeeJpaRepository.findByWorkSpaces(WorkSpace.HEALTH)).thenReturn(List.of(entity()));
        List<Employee> employees = employeePersistenceAdapter.findAllByWorkSpace(WorkSpace.HEALTH);
        assertEquals(Set.of(WorkSpace.HEALTH), employees.get(0).getWorkSpaces());
    }

    @Test
    void existsByEmailReturnsRepositoryResult() {
        when(employeeJpaRepository.existsByEmail("juan@example.com")).thenReturn(true);
        boolean exists = employeePersistenceAdapter.existsByEmail("juan@example.com");
        assertTrue(exists);
    }

    @Test
    void existsByDocumentNumberReturnsRepositoryResult() {
        when(employeeJpaRepository.existsByDocumentNumber("12345")).thenReturn(true);
        boolean exists = employeePersistenceAdapter.existsByDocumentNumber("12345");
        assertTrue(exists);
    }

    private Employee employee() {
        return new Employee(1L, new EmployeeCode("1001"), new NormalizedText("juan"),
                new NormalizedText("perez"), DocumentType.CC, new DocumentNumber("12345"),
                new Email("juan@example.com"), true, false,
                LocalDate.of(2026, 1, 1), AcademicLevel.BACHILLERATO, Set.of(WorkSpace.HEALTH));
    }

    private EmployeeJpaEntity entity() {
        EmployeeJpaEntity entity = new EmployeeJpaEntity();
        entity.setId(1L);
        entity.setCode("1001");
        entity.setName("juan");
        entity.setLastName("perez");
        entity.setDocumentType("CC");
        entity.setDocumentNumber("12345");
        entity.setEmail("juan@example.com");
        entity.setActive(true);
        entity.setSystemAccess(false);
        entity.setRegistrationDate(LocalDate.of(2026, 1, 1));
        entity.setAcademicLevel("BACHILLERATO");
        entity.setWorkSpaces(Set.of(WorkSpace.HEALTH));
        return entity;
    }
}

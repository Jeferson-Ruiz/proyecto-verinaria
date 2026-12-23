package com.msvc.employee.aplication.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.msvc.employee.domain.DocumentNumber;
import com.msvc.employee.domain.Email;
import com.msvc.employee.domain.NormalizedText;
import com.msvc.employee.domain.exception.InvalidWorkSpaceException;
import com.msvc.employee.domain.models.Employee;
import com.msvc.employee.domain.models.User;
import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.domain.port.in.UserUseCase;
import com.msvc.employee.domain.port.out.AuthUserNotifierPort;
import com.msvc.employee.domain.port.out.EmployeeRepositoryPort;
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
class EmployeeServiceTest {

    @Mock
    private EmployeeRepositoryPort employeeRepositoryPort;

    @Mock
    private UserUseCase userUseCase;

    @Mock
    private AuthUserNotifierPort authUserNotifierPort;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createWithEmptyWorkSpacesAssignsDefault() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setEmail(new Email("juan@example.com"));
        employee.setDocumentNumber(new DocumentNumber("12345"));
        when(employeeRepositoryPort.save(any(Employee.class))).thenReturn(employee);
        employeeService.create(employee, Set.of());
        assertNotNull(employee);
        verify(employeeRepositoryPort, times(2)).save(employee);
        assertEquals(Set.of(WorkSpace.EMPLOYEES), employee.getWorkSpaces());
    }

    @Test
    void createAssignsCodeFromSavedId() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setEmail(new Email("juan@example.com"));
        employee.setDocumentNumber(new DocumentNumber("12345"));
        when(employeeRepositoryPort.save(any(Employee.class))).thenReturn(employee);
        employeeService.create(employee, Set.of());
        assertEquals("1001", employee.getCode().value());
    }

    @Test
    void createWithDuplicateEmailThrowsException() {
        Employee employee = new Employee();
        employee.setEmail(new Email("juan@example.com"));
        when(employeeRepositoryPort.existsByEmail("juan@example.com")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeService.create(employee, Set.of()));

        assertEquals("juan@example.com ya registrado", exception.getMessage());
    }

    @Test
    void createWithDuplicateDocumentNumberThrowsException() {
        Employee employee = new Employee();
        employee.setEmail(new Email("juan@example.com"));
        employee.setDocumentNumber(new DocumentNumber("12345"));
        when(employeeRepositoryPort.existsByDocumentNumber("12345")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeService.create(employee, Set.of()));

        assertEquals("12345 ya registrado", exception.getMessage());
    }

    @Test
    void createWithInvalidWorkSpaceThrowsException() {
        Employee employee = new Employee();

        InvalidWorkSpaceException exception = assertThrows(InvalidWorkSpaceException.class,
                () -> employeeService.create(employee, Set.of("VENTAS")));

        assertEquals("Area VENTAS inexistente", exception.getMessage());
    }

    @Test
    void createWithSystemAccessNotifiesAuthUser() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName(new NormalizedText("juan"));
        employee.setDocumentNumber(new DocumentNumber("12345"));
        employee.setEmail(new Email("juan@example.com"));
        employee.setSystemAccess(true);
        User user = new User();
        user.setPassword("hash");
        when(employeeRepositoryPort.save(any(Employee.class))).thenReturn(employee);
        when(userUseCase.createForEmployee(1L)).thenReturn(user);

        employeeService.create(employee, Set.of());

        verify(authUserNotifierPort).authNotify(new AuthUserNotifierPort.AuthUserData(
                1L, "juan@example.com", "hash", Set.of(WorkSpace.EMPLOYEES), true));
    }

    @Test
    void updateEmailWithDuplicateThrowsException() {
        Employee employee = new Employee();
        when(employeeRepositoryPort.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepositoryPort.existsByEmail("nuevo@example.com")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeService.updateEmail(1L, new Email("nuevo@example.com")));

        assertEquals("nuevo@example.com ya registrado", exception.getMessage());
    }

    @Test
    void updateActiveNotifiesEnabled() {
        Employee employee = new Employee();
        employee.setSystemAccess(true);
        when(employeeRepositoryPort.findById(1L)).thenReturn(Optional.of(employee));
        when(userUseCase.findByEmployeeId(1L)).thenReturn(Optional.of(new User()));

        employeeService.updateActive(1L, false);

        verify(authUserNotifierPort).updateEnabled(1L, false);
    }

    @Test
    void updateSystemAccessCreatesUserWhenEnabled() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setSystemAccess(false);
        when(employeeRepositoryPort.findById(1L)).thenReturn(Optional.of(employee));
        when(userUseCase.existsByEmployeeId(1L)).thenReturn(false);

        employeeService.updateSystemAccess(1L, true);

        verify(userUseCase).createForEmployee(1L);
    }

    @Test
    void deleteEmployeeNotifiesDisabled() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setSystemAccess(true);
        when(employeeRepositoryPort.findById(1L)).thenReturn(Optional.of(employee));
        when(userUseCase.findByEmployeeId(1L)).thenReturn(Optional.of(new User()));

        employeeService.deleteEmployee(1L);

        verify(authUserNotifierPort).updateEnabled(1L, false);
    }

    @Test
    void searchAllSortsByRegistrationDate() {
        Employee later = new Employee();
        later.setRegistrationDate(LocalDate.of(2026, 2, 1));
        Employee earlier = new Employee();
        earlier.setRegistrationDate(LocalDate.of(2026, 1, 1));
        when(employeeRepositoryPort.findAll()).thenReturn(List.of(later, earlier));

        List<Employee> employees = employeeService.searchAll();

        assertEquals(List.of(earlier, later), employees);
    }

    @Test
    void searchByCodeConcatenatesFullName() {
        Employee employee = new Employee();
        employee.setName(new NormalizedText("juan"));
        employee.setLastName(new NormalizedText("perez"));
        when(employeeRepositoryPort.findByCode("1001")).thenReturn(Optional.of(employee));

        String fullName = employeeService.searchByCode("1001");

        assertEquals("juanperez", fullName);
    }
}

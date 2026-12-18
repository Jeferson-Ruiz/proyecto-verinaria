package com.msvc.employee.aplication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.msvc.employee.domain.DocumentNumber;
import com.msvc.employee.domain.Email;
import com.msvc.employee.domain.NormalizedText;
import com.msvc.employee.domain.exception.EntityNotFoundException;
import com.msvc.employee.domain.models.Employee;
import com.msvc.employee.domain.models.User;
import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.domain.port.out.EmployeeRepositoryPort;
import com.msvc.employee.domain.port.out.PasswordEncoderPort;
import com.msvc.employee.domain.port.out.UserRepositoryPort;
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
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private EmployeeRepositoryPort employeeRepositoryPort;

    @Mock
    private PasswordEncoderPort passwordEncoderPort;

    @InjectMocks
    private UserService userService;

    @Test
    void seachAllUserReturnsUsersSortedByRegistrationDate() {
        User later = new User();
        later.setRegistrationDate(LocalDate.of(2026, 2, 1));
        User earlier = new User();
        earlier.setRegistrationDate(LocalDate.of(2026, 1, 1));
        when(userRepositoryPort.findAll()).thenReturn(List.of(later, earlier));

        List<User> users = userService.seachAllUser();

        assertEquals(List.of(earlier, later), users);
    }

    @Test
    void createSetsEncodedPasswordFromNameAndDocument() {
        User user = userWithEmployeeId(1L);
        when(employeeRepositoryPort.findById(1L)).thenReturn(Optional.of(employeeWithCredentials()));
        when(passwordEncoderPort.encode("ju12345")).thenAnswer(invocation -> "enc:" + invocation.getArgument(0));

        userService.create(user);

        assertEquals("enc:ju12345", user.getPassword());
    }

    @Test
    void createSetsEmployeeEmail() {
        User user = userWithEmployeeId(1L);
        when(employeeRepositoryPort.findById(1L)).thenReturn(Optional.of(employeeWithCredentials()));

        userService.create(user);

        assertEquals("juan@example.com", user.getEmail());
    }

    @Test
    void createSetsEmployeeWorkSpaces() {
        User user = userWithEmployeeId(1L);
        when(employeeRepositoryPort.findById(1L)).thenReturn(Optional.of(employeeWithCredentials()));

        userService.create(user);

        assertEquals(Set.of(WorkSpace.HEALTH), user.getWorkSpaces());
    }

    @Test
    void createWithMissingEmployeeThrowsEntityNotFoundException() {
        User user = userWithEmployeeId(1L);
        when(employeeRepositoryPort.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> userService.create(user));

        assertEquals("Entity not found with id: 1", exception.getMessage());
    }

    @Test
    void updateEmailByEmployeeIdDoesNotSaveMissingUser() {
        when(userRepositoryPort.findByEmployeeId(1L)).thenReturn(Optional.empty());

        userService.updateEmailByEmployeeId(1L, "nuevo@example.com");

        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    void updatePasswordWithWrongOldPasswordThrowsIllegalArgumentException() {
        User user = new User();
        user.setPassword("hash");
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoderPort.matches("wrong", "hash")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> userService.updatePassword(1L, "newPassword", "wrong"));
    }

    @Test
    void updatePasswordWithWrongOldPasswordLeavesPasswordUnchanged() {
        User user = new User();
        user.setPassword("hash");
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoderPort.matches("wrong", "hash")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> userService.updatePassword(1L, "newPassword", "wrong"));

        assertEquals("hash", user.getPassword());
    }

    @Test
    void updatePasswordSetsEncodedNewPassword() {
        User user = new User();
        user.setPassword("hash");
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoderPort.matches("old", "hash")).thenReturn(true);
        when(passwordEncoderPort.encode("newPassword")).thenReturn("newHash");

        userService.updatePassword(1L, "newPassword", "old");

        assertEquals("newHash", user.getPassword());
    }

    private User userWithEmployeeId(Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        User user = new User();
        user.setEmployee(employee);
        return user;
    }

    private Employee employeeWithCredentials() {
        Employee employee = new Employee();
        employee.setEmail(new Email("juan@example.com"));
        employee.setName(new NormalizedText("juan"));
        employee.setDocumentNumber(new DocumentNumber("12345"));
        employee.setWorkSpaces(Set.of(WorkSpace.HEALTH));
        return employee;
    }
}

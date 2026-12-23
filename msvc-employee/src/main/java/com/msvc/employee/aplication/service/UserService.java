package com.msvc.employee.aplication.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import com.msvc.employee.domain.exception.EntityNotFoundException;
import com.msvc.employee.domain.models.Employee;
import com.msvc.employee.domain.models.User;
import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.domain.port.in.UserUseCase;
import com.msvc.employee.domain.port.out.EmployeeRepositoryPort;
import com.msvc.employee.domain.port.out.PasswordEncoderPort;
import com.msvc.employee.domain.port.out.UserRepositoryPort;

@Service
public class UserService implements UserUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final EmployeeRepositoryPort employeeRepositoryPort;
    private final PasswordEncoderPort passwordEncoderPort;

    public UserService(UserRepositoryPort userRepositoryPort,
            EmployeeRepositoryPort employeeRepositoryPort,
            PasswordEncoderPort passwordEncoderPort) {
        this.userRepositoryPort = userRepositoryPort;
        this.employeeRepositoryPort = employeeRepositoryPort;
        this.passwordEncoderPort = passwordEncoderPort;
    }

    @Override
    public List<User> seachAllUser() {
        return userRepositoryPort.findAll().stream()
                .sorted(Comparator.comparing(User::getRegistrationDate))
                .toList();
    }

    @Override
    public User searchByEmail(String email) {
        return userRepositoryPort.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException(email));
    }

    @Override
    public User create(User user) {
        Employee employee = findEmployeeById(user.getEmployee().getId());

        user.setEmail(employee.getEmail().value());
        String password = buildPassword(employee.getName().value(), employee.getDocumentNumber().value());
        user.setPassword(passwordEncoderPort.encode(password));
        user.setRegistrationDate(LocalDate.now());
        user.setSystemAccess(employee.isSystemAccess());
        user.setWorkSpaces(employee.getWorkSpaces());

        return userRepositoryPort.save(user);
    }

    @Override
    public User createForEmployee(Long employeeId) {
        Employee employee = new Employee();
        employee.setId(employeeId);
        User user = new User();
        user.setEmployee(employee);
        return create(user);
    }

    @Override
    public boolean existsByEmployeeId(Long employeeId) {
        return userRepositoryPort.existsByEmployeeId(employeeId);
    }

    @Override
    public Optional<User> findByEmployeeId(Long employeeId) {
        return userRepositoryPort.findByEmployeeId(employeeId);
    }

    @Override
    public void updateEmailByEmployeeId(Long employeeId, String email) {
        userRepositoryPort.findByEmployeeId(employeeId).ifPresent(user -> {
            user.setEmail(email);
            userRepositoryPort.save(user);
        });
    }

    @Override
    public void updateSystemAccessByEmployeeId(Long employeeId, boolean systemAccess) {
        userRepositoryPort.findByEmployeeId(employeeId).ifPresent(user -> {
            user.setSystemAccess(systemAccess);
            userRepositoryPort.save(user);
        });
    }

    @Override
    public void updateWorkSpacesByEmployeeId(Long employeeId, Set<WorkSpace> workSpaces) {
        userRepositoryPort.findByEmployeeId(employeeId).ifPresent(user -> {
            user.setWorkSpaces(workSpaces);
            userRepositoryPort.save(user);
        });
    }

    @Override
    public void updatePassword(Long id, String newPassword, String oldPassword) {
        User user = findUserById(id);
        if (!passwordEncoderPort.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException();
        }
        user.setPassword(passwordEncoderPort.encode(newPassword));
        userRepositoryPort.save(user);
    }

    // helper
    private Employee findEmployeeById(Long id) {
        return employeeRepositoryPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }

    private User findUserById(Long id) {
        return userRepositoryPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }

    private String buildPassword(String name, String documentNumber) {
        StringBuilder builder = new StringBuilder();
        builder.append(name.substring(0, 2).toLowerCase());
        builder.append(documentNumber);
        return builder.toString();
    }

}

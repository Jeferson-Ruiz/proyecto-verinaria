package com.msvc.employee.aplication.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.msvc.employee.domain.Email;
import com.msvc.employee.domain.EmployeeCode;
import com.msvc.employee.domain.NormalizedText;
import com.msvc.employee.domain.exception.EntityNotFoundException;
import com.msvc.employee.domain.exception.InvalidWorkSpaceException;
import com.msvc.employee.domain.models.AcademicLevel;
import com.msvc.employee.domain.models.DocumentType;
import com.msvc.employee.domain.models.Employee;
import com.msvc.employee.domain.models.User;
import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.domain.port.in.EmployeeUseCase;
import com.msvc.employee.domain.port.in.UserUseCase;
import com.msvc.employee.domain.port.out.AuthUserNotifierPort;
import com.msvc.employee.domain.port.out.EmployeeRepositoryPort;

@Service
public class EmployeeService implements EmployeeUseCase {

    private final EmployeeRepositoryPort employeeRepositoryPort;
    private final UserUseCase userUseCase;
    private final AuthUserNotifierPort authUserNotifierPort;

    public EmployeeService(EmployeeRepositoryPort employeeRepositoryPort,
            UserUseCase userUseCase,
            AuthUserNotifierPort authUserNotifierPort) {
        this.employeeRepositoryPort = employeeRepositoryPort;
        this.userUseCase = userUseCase;
        this.authUserNotifierPort = authUserNotifierPort;
    }

    @Override
    @Transactional
    public Employee create(Employee employee, Set<String> workSpaceIds) {
        employee.setWorkSpaces(resolveWorkSpaces(workSpaceIds));
        validateEmail(employee.getEmail());
        validateIdentificationNumber(employee.getDocumentNumber().value());
        employee.setActive(true);
        employee.setRegistrationDate(LocalDate.now());
        Employee employeeSave = employeeRepositoryPort.save(employee);
        employeeSave.setCode(EmployeeCode.fromId(employeeSave.getId()));
        employeeSave = employeeRepositoryPort.save(employeeSave);

        if (employeeSave.isSystemAccess()) {
            User user = userUseCase.createForEmployee(employeeSave.getId());
            authUserNotifierPort.authNotify(toAuthUserData(employeeSave, user));
        }

        return employeeSave;
    }

    @Override
    public List<Employee> searchAll() {
        return employeeRepositoryPort.findAll()
                .stream()
                .sorted(Comparator.comparing(Employee::getRegistrationDate))
                .toList();
    }

    @Override
    public String searchByCode(String code) {
        Employee employee = employeeRepositoryPort.findByCode(code)
                .orElseThrow(() -> new EntityNotFoundException(code));

        return employee.getName().value() + employee.getLastName().value();
    }

    @Override
    public Employee searchByDocumentNumber(String number) {
        return employeeRepositoryPort.findByIdentificationNumber(number)
                .orElseThrow(() -> new EntityNotFoundException(number));
    }

    @Override
    public List<Employee> searchByWorkSpace(WorkSpace workSpace) {
        return employeeRepositoryPort.findAllByWorkSpace(workSpace)
                .stream()
                .sorted(Comparator.comparing(Employee::getRegistrationDate))
                .toList();
    }

    @Override
    public void updateName(Long id, NormalizedText name) {
        Employee employee = employeeRepositoryPort.findById(id).orElseThrow();
        employee.setName(name);
        employeeRepositoryPort.save(employee);
    }

    @Override
    public void updateLastName(Long id, NormalizedText lastName) {
        Employee employee = findById(id);
        employee.setLastName(lastName);
        employeeRepositoryPort.save(employee);
    }

    @Override
    public void updateDocumentType(Long id, DocumentType documentType) {
        Employee employee = findById(id);
        employee.setDocumentType(documentType);
        employeeRepositoryPort.save(employee);
    }

    @Override
    @Transactional
    public void updateEmail(Long id, Email email) {
        Employee employee = findById(id);
        validateEmail(email);
        employee.setEmail(email);
        employeeRepositoryPort.save(employee);
        userUseCase.updateEmailByEmployeeId(id, email.value());

        userUseCase.findByEmployeeId(id)
                .ifPresent(user -> authUserNotifierPort.updateEmail(id, email.value()));
    }

    @Override
    @Transactional
    public void updateActive(Long id, boolean status) {
        Employee employee = findById(id);
        employee.setActive(status);
        employeeRepositoryPort.save(employee);

        boolean enabled = status && employee.isSystemAccess();
        userUseCase.findByEmployeeId(id)
                .ifPresent(user -> authUserNotifierPort.updateEnabled(id, enabled));
    }

    @Override
    @Transactional
    public void updateSystemAccess(Long id, boolean access) {
        Employee employee = findById(id);
        boolean wasAccess = employee.isSystemAccess();
        employee.setSystemAccess(access);
        employeeRepositoryPort.save(employee);

        boolean userExists = userUseCase.existsByEmployeeId(employee.getId());

        if (access != wasAccess) {
            if (access && !userExists) {
                userUseCase.createForEmployee(employee.getId());
            } else if (userExists) {
                userUseCase.updateSystemAccessByEmployeeId(employee.getId(), access);
            }
            userUseCase.findByEmployeeId(employee.getId())
                    .ifPresent(user -> authUserNotifierPort.authNotify(toAuthUserData(employee, user)));
        }
    }

    @Override
    public void updateAcademicLevel(Long id, AcademicLevel academicLevel) {
        Employee employee = findById(id);
        employee.setAcademicLevel(academicLevel);
        employeeRepositoryPort.save(employee);
    }

    @Override
    @Transactional
    public void updateWorkSpace(Long id, Set<String> workSpaces) {
        Set<WorkSpace> resolved = resolveWorkSpaces(workSpaces);
        Employee employee = findById(id);
        employee.setWorkSpaces(resolved);
        employeeRepositoryPort.save(employee);
        userUseCase.updateWorkSpacesByEmployeeId(id, resolved);

        userUseCase.findByEmployeeId(id)
                .ifPresent(user -> authUserNotifierPort.updateAreas(id, resolved));
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = findById(id);
        employee.setActive(false);
        employee.setSystemAccess(false);
        employeeRepositoryPort.save(employee);
        userUseCase.updateSystemAccessByEmployeeId(id, false);

        userUseCase.findByEmployeeId(id)
                .ifPresent(user -> authUserNotifierPort.updateEnabled(id, false));
    }

    // helpers
    private AuthUserNotifierPort.AuthUserData toAuthUserData(Employee employee, User user) {
        return new AuthUserNotifierPort.AuthUserData(
                employee.getId(),
                employee.getEmail().value(),
                user.getPassword(),
                employee.getWorkSpaces(),
                employee.isActive() && employee.isSystemAccess());
    }

    private Set<WorkSpace> resolveWorkSpaces(Set<String> workSpaces) {
        if (workSpaces == null || workSpaces.isEmpty()) {
            return Set.of(WorkSpace.EMPLOYEES);
        }
        Set<WorkSpace> resolved = new LinkedHashSet<>();
        for (String workSpace : workSpaces) {
            try {
                resolved.add(WorkSpace.valueOf(workSpace.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException | NullPointerException e) {
                throw new InvalidWorkSpaceException(workSpace);
            }
        }
        return resolved;
    }

    private void validateIdentificationNumber(String number) {
        if (employeeRepositoryPort.existsByDocumentNumber(number)) {
            throw new IllegalArgumentException(number + " ya registrado");
        }
    }

    private void validateEmail(Email email) {
        if (employeeRepositoryPort.existsByEmail(email.value())) {
            throw new IllegalArgumentException(email.value() + " ya registrado");
        }
    }

    private Employee findById(Long id) {
        return employeeRepositoryPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }
}

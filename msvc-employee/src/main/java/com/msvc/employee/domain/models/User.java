package com.msvc.employee.domain.models;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

public class User {
    private Long id;
    private String email;
    private String password;
    private boolean systemAccess;
    private Set<WorkSpace> workSpaces = new LinkedHashSet<>();
    private Employee employee;
    private LocalDate registrationDate;

    public User() {
    }

    public User(Long id, String email, String password, boolean systemAccess, Set<WorkSpace> workSpaces,
            Employee employee) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.systemAccess = systemAccess;
        this.workSpaces = workSpaces == null ? new LinkedHashSet<>() : workSpaces;
        this.employee = employee;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isSystemAccess() {
        return systemAccess;
    }

    public void setSystemAccess(boolean systemAccess) {
        this.systemAccess = systemAccess;
    }

    public Set<WorkSpace> getWorkSpaces() {
        return workSpaces;
    }

    public void setWorkSpaces(Set<WorkSpace> workSpaces) {
        this.workSpaces = workSpaces == null ? new LinkedHashSet<>() : workSpaces;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

}

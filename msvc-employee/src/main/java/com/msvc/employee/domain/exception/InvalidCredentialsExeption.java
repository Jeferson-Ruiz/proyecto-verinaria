package com.msvc.employee.domain.exception;

public class InvalidCredentialsExeption extends RuntimeException {

    public InvalidCredentialsExeption() {
        super("Invalid credentials");
    }
}

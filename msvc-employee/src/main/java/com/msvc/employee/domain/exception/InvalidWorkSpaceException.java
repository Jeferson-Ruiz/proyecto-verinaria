package com.msvc.employee.domain.exception;

public class InvalidWorkSpaceException extends RuntimeException {

    public InvalidWorkSpaceException(String workSpace) {
        super("Area " + workSpace + " inexistente");
    }
}

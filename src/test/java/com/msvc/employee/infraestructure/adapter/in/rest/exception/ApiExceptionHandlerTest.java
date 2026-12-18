package com.msvc.employee.infraestructure.adapter.in.rest.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.msvc.employee.domain.exception.EntityNotFoundException;
import com.msvc.employee.domain.exception.InvalidCredentialsExeption;
import com.msvc.employee.domain.exception.InvalidWorkSpaceException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void handleNotFoundReturnsNotFound() {
        ResponseEntity<ErrorResponse> response = handler.handleNotFound(new EntityNotFoundException(1L));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("NOT_FOUND", response.getBody().error());
    }

    @Test
    void handleInvalidCredentialsReturnsUnauthorized() {
        ResponseEntity<ErrorResponse> response = handler.handleInvalidCredentials(new InvalidCredentialsExeption());
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("INVALID_CREDENTIALS", response.getBody().error());
    }

    @Test
    void handleBadRequestReturnsBadRequest() {
        ResponseEntity<ErrorResponse> response = handler.handleBadRequest(new IllegalArgumentException("dato inválido"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("BAD_REQUEST", response.getBody().error());
    }

    @Test
    void handleInvalidWorkSpaceReturnsBadRequest() {
        ResponseEntity<ErrorResponse> response = handler.handleInvalidWorkSpace(new InvalidWorkSpaceException("VENTAS"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("INVALID_WORKSPACE", response.getBody().error());
    }

    @Test
    void handleUnexpectedReturnsInternalServerError() {
        ResponseEntity<ErrorResponse> response = handler.handleUnexpected(new Exception("boom"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("INTERNAL_ERROR", response.getBody().error());
    }
}

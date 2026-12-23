package com.msvc.oauth.domain.exception;

public class AuthUserNotFoundException extends RuntimeException {

    public AuthUserNotFoundException(Long empleadoId) {
        super("Usuario no encontrado: " + empleadoId);
    }
}

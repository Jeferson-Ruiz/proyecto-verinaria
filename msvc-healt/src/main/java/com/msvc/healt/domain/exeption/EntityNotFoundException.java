package com.msvc.healt.domain.exeption;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(Object id) {
        super("Entidad no encontrada: " + id);
    }
}

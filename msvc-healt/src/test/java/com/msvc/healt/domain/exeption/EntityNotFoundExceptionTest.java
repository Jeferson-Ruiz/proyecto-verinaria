package com.msvc.healt.domain.exeption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class EntityNotFoundExceptionTest {

    @Test
    void constructorIncludesIdInMessage() {
        Long id = 5L;
        EntityNotFoundException exception = new EntityNotFoundException(id);
        assertEquals("Entidad no encontrada: 5", exception.getMessage());
    }
}

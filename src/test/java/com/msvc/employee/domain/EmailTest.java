package com.msvc.employee.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class EmailTest {

    @Test
    void constructorTrimsAndLowercasesEmail() {
        String email = "  JUAN@EXAMPLE.COM  ";
        Email normalizado = new Email(email);
        assertEquals("juan@example.com", normalizado.value());
    }

    @Test
    void constructorWithInvalidFormatThrowsException() {
        String email = "sin-arroba";
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
                () -> new Email(email));
        assertEquals("Email inválido", excepcion.getMessage());
    }

    @Test
    void constructorWithNullThrowsException() {
        String email = null;
        NullPointerException excepcion = assertThrows(NullPointerException.class,
                () -> new Email(email));
        assertEquals("El email es obligatorio", excepcion.getMessage());
    }
}

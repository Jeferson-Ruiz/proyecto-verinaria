package com.msvc.healt.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class EmailTest {

    @Test
    void constructorTrimsAndLowercasesEmail() {
        String email = "  Foo@Bar.COM ";
        Email result = new Email(email);
        assertEquals("foo@bar.com", result.value());
    }

    @Test
    void constructorWithNullEmailThrowsException() {
        String email = null;
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new Email(email));
        assertEquals("El email es obligatorio", exception.getMessage());
    }

    @Test
    void constructorWithInvalidEmailThrowsException() {
        String email = "sin-arroba";
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new Email(email));
        assertEquals("Email inválido", exception.getMessage());
    }
}

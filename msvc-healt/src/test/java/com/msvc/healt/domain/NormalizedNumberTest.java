package com.msvc.healt.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class NormalizedNumberTest {

    @Test
    void constructorTrimsNumber() {
        String number = " 123 ";
        NormalizedNumber result = new NormalizedNumber(number);
        assertEquals("123", result.value());
    }

    @Test
    void constructorWithNullNumberThrowsException() {
        String number = null;
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new NormalizedNumber(number));
        assertEquals("El número de documento es obligatorio", exception.getMessage());
    }

    @Test
    void constructorWithEmptyNumberThrowsException() {
        String number = "";
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new NormalizedNumber(number));
        assertEquals("El número de documento no puede estar vacío", exception.getMessage());
    }

    @Test
    void constructorWithNonDigitNumberThrowsException() {
        String number = "12a";
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new NormalizedNumber(number));
        assertEquals("El número de documento solo puede contener dígitos del 0 al 9", exception.getMessage());
    }
}

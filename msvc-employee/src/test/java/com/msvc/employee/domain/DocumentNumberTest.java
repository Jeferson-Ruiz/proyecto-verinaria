package com.msvc.employee.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class DocumentNumberTest {

    @Test
    void constructorTrimsSpaces() {
        String numero = " 12345 ";
        DocumentNumber documento = new DocumentNumber(numero);
        assertNotNull(documento);
        assertEquals("12345", documento.value());
    }

    @Test
    void constructorWithLettersThrowsException() {
        String numero = "12a45";
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
                () -> new DocumentNumber(numero));
        assertEquals("El número de documento solo puede contener dígitos del 0 al 9", excepcion.getMessage());
    }

    @Test
    void constructorWithBlankValueThrowsException() {
        String numero = "  ";
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
                () -> new DocumentNumber(numero));
        assertEquals("El número de documento no puede estar vacío", excepcion.getMessage());
    }

    @Test
    void constructorWithNullThrowsException() {
        String numero = null;
        NullPointerException excepcion = assertThrows(NullPointerException.class,
                () -> new DocumentNumber(numero));
        assertEquals("El número de documento es obligatorio", excepcion.getMessage());
    }
}

package com.msvc.employee.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class NormalizedTextTest {

    @Test
    void constructorTrimsAndLowercasesText() {
        String texto = "  JUAN Pérez  ";
        NormalizedText normalizado = new NormalizedText(texto);
        assertEquals("juan pérez", normalizado.value());
    }

    @Test
    void constructorWithBlankTextThrowsException() {
        String texto = "   ";
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
                () -> new NormalizedText(texto));
        assertEquals("El texto no puede estar vacío", excepcion.getMessage());
    }

    @Test
    void constructorWithNullThrowsException() {
        String texto = null;
        NullPointerException excepcion = assertThrows(NullPointerException.class,
                () -> new NormalizedText(texto));
        assertEquals("El texto es obligatorio", excepcion.getMessage());
    }
}
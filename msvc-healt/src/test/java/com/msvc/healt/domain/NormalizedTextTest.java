package com.msvc.healt.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class NormalizedTextTest {

    @Test
    void constructorTrimsAndLowercasesText() {
        String text = "  HOLA ";
        NormalizedText result = new NormalizedText(text);
        assertEquals("hola", result.value());
    }

    @Test
    void constructorWithNullTextThrowsException() {
        String text = null;
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new NormalizedText(text));
        assertEquals("El texto es obligatorio", exception.getMessage());
    }

    @Test
    void constructorWithEmptyTextThrowsException() {
        String text = "";
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new NormalizedText(text));
        assertEquals("El texto no puede estar vacío", exception.getMessage());
    }

    @Test
    void constructorWithBlankTextThrowsException() {
        String text = "   ";
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new NormalizedText(text));
        assertEquals("El texto no puede estar vacío", exception.getMessage());
    }
}

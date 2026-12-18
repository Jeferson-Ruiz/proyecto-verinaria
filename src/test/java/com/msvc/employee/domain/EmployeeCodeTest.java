package com.msvc.employee.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class EmployeeCodeTest {

    @Test
    void fromIdGeneratesFourDigitCode() {
        Long id = 1L;
        EmployeeCode codigo = EmployeeCode.fromId(id);
        assertEquals("1001", codigo.value());
    }

    @Test
    void constructorWithThreeDigitsThrowsException() {
        String valor = "999";
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
                () -> new EmployeeCode(valor));
        assertEquals("El código debe tener 4 dígitos", excepcion.getMessage());
    }

    @Test
    void constructorWithLettersThrowsException() {
        String valor = "10a1";
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
                () -> new EmployeeCode(valor));
        assertEquals("El código debe tener 4 dígitos", excepcion.getMessage());
    }

    @Test
    void constructorWithBaseCodeThrowsException() {
        String valor = "1000";
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
                () -> new EmployeeCode(valor));
        assertEquals("El código debe empezar en 1001", excepcion.getMessage());
    }
}

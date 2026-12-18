package com.msvc.employee.infraestructure.adapter.out.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BcryptPasswordEncoderAdapterTest {

    private final BcryptPasswordEncoderAdapter adapter = new BcryptPasswordEncoderAdapter();

    @Test
    void encodeDoesNotReturnRawPassword() {
        String encoded = adapter.encode("secret");
        assertNotEquals("secret", encoded);
    }

    @Test
    void matchesReturnsTrueForCorrectPassword() {
        String encoded = adapter.encode("secret");
        assertTrue(adapter.matches("secret", encoded));
    }

    @Test
    void matchesReturnsFalseForWrongPassword() {
        String encoded = adapter.encode("secret");
        assertFalse(adapter.matches("wrong", encoded));
    }
}

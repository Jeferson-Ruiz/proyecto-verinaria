package com.msvc.healt.domain.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.Email;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.port.out.OwnerRepositoryPort;

@ExtendWith(MockitoExtension.class)
class OwnerUniquenessValidatorTest {

    @Mock
    private OwnerRepositoryPort ownerRepository;

    private OwnerUniquenessValidator validator;

    @BeforeEach
    void setUp() {
        validator = new OwnerUniquenessValidator(ownerRepository);
    }

    @Test
    void ensureDocumentNumberIsUniqueWithExistingDocumentThrowsException() {
        when(ownerRepository.existsByDocumentNumer("123")).thenReturn(true);
        NormalizedNumber documentNumber = new NormalizedNumber("123");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> validator.ensureDocumentNumberIsUnique(documentNumber));

        assertEquals("El número de documento ya está registrado", exception.getMessage());
    }

    @Test
    void ensureDocumentNumberIsUniqueWithNewDocumentDoesNotThrow() {
        when(ownerRepository.existsByDocumentNumer("123")).thenReturn(false);
        NormalizedNumber documentNumber = new NormalizedNumber("123");

        assertDoesNotThrow(() -> validator.ensureDocumentNumberIsUnique(documentNumber));
    }

    @Test
    void ensureEmailIsUniqueWithExistingEmailThrowsException() {
        when(ownerRepository.existsByEmail("foo@bar.com")).thenReturn(true);
        Email email = new Email("foo@bar.com");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> validator.ensureEmailIsUnique(email));

        assertEquals("El email ya está registrado", exception.getMessage());
    }

    @Test
    void ensureEmailIsUniqueWithNewEmailDoesNotThrow() {
        when(ownerRepository.existsByEmail("foo@bar.com")).thenReturn(false);
        Email email = new Email("foo@bar.com");

        assertDoesNotThrow(() -> validator.ensureEmailIsUnique(email));
    }
}

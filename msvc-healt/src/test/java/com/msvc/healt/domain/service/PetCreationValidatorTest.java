package com.msvc.healt.domain.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.models.Pet;

class PetCreationValidatorTest {

    @Test
    void ensurePetIsValidWithNullPetThrowsException() {
        Pet pet = null;
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> PetCreationValidator.ensurePetIsValid(pet));

        assertEquals("La mascota es obligatoria", exception.getMessage());
    }

    @Test
    void ensurePetIsValidWithoutOwnerThrowsException() {
        Pet pet = new Pet();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> PetCreationValidator.ensurePetIsValid(pet));

        assertEquals("La mascota debe estar asociada a un propietario", exception.getMessage());
    }

    @Test
    void ensurePetIsValidWithOwnerDoesNotThrow() {
        Pet pet = new Pet();
        pet.setOwner(new Owner());
        assertDoesNotThrow(() -> PetCreationValidator.ensurePetIsValid(pet));
    }
}

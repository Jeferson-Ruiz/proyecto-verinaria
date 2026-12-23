package com.msvc.healt.aplication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.Email;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.DocumentType;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.models.Pet;
import com.msvc.healt.domain.port.in.OwnerUseCase;
import com.msvc.healt.domain.port.in.PetUseCase;

@ExtendWith(MockitoExtension.class)
class RegisterPetWithOwnerServiceTest {

    @Mock
    private OwnerUseCase ownerUseCase;

    @Mock
    private PetUseCase petUseCase;

    @InjectMocks
    private RegisterPetWithOwnerService registerPetWithOwnerService;

    private Owner completeOwner() {
        Owner owner = new Owner();
        owner.setName(new NormalizedText("ana"));
        owner.setLastName(new NormalizedText("perez"));
        owner.setDocumentType(DocumentType.CC);
        owner.setDocumentNumer(new NormalizedNumber("123"));
        owner.setEmail(new Email("ana@correo.com"));
        owner.setNumberPhone(new NormalizedNumber("3001234567"));
        return owner;
    }

    @Test
    void createWithNullPetThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> registerPetWithOwnerService.create(null));

        assertEquals("La mascota es obligatoria", exception.getMessage());
    }

    @Test
    void createWithIncompleteOwnerThrowsException() {
        Owner owner = new Owner();
        owner.setDocumentNumer(new NormalizedNumber("123"));
        Pet pet = new Pet();
        pet.setOwner(owner);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> registerPetWithOwnerService.create(pet));

        assertEquals("La información del propietario es obligatoria para registrar una nueva mascota con propietario",
                exception.getMessage());
    }

    @Test
    void createRegistersOwnerAndPet() {
        Pet pet = new Pet();
        pet.setOwner(completeOwner());
        Owner created = new Owner();
        created.setId(7L);
        when(ownerUseCase.create(pet.getOwner())).thenReturn(created);
        when(petUseCase.createPet(pet)).thenReturn(pet);

        Pet result = registerPetWithOwnerService.create(pet);

        assertEquals(created, result.getOwner());
    }
}

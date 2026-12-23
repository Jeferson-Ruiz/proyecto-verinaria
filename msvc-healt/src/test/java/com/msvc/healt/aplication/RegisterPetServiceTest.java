package com.msvc.healt.aplication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.exeption.EntityNotFoundException;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.models.Pet;
import com.msvc.healt.domain.port.in.PetUseCase;
import com.msvc.healt.domain.port.out.OwnerRepositoryPort;
import com.msvc.healt.domain.port.out.PetRepositoryPort;

@ExtendWith(MockitoExtension.class)
class RegisterPetServiceTest {

    @Mock
    private OwnerRepositoryPort ownerRepositoryPort;

    @Mock
    private PetUseCase petUseCase;

    @Mock
    private PetRepositoryPort petRepositoryPort;

    @InjectMocks
    private RegisterPetService registerPetService;

    private Pet petWithOwnerDocument(String document) {
        Pet pet = new Pet();
        pet.setName(new NormalizedText("luna"));
        pet.setSpecies(new NormalizedText("perro"));
        Owner owner = new Owner();
        owner.setDocumentNumer(new NormalizedNumber(document));
        pet.setOwner(owner);
        return pet;
    }

    @Test
    void createWithOwnerWithoutDocumentThrowsException() {
        Pet pet = new Pet();
        pet.setOwner(new Owner());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> registerPetService.create(pet));

        assertEquals("El número de documento del propietario es obligatorio", exception.getMessage());
    }

    @Test
    void createWithUnknownOwnerThrowsException() {
        Pet pet = petWithOwnerDocument("123");
        when(ownerRepositoryPort.findByDocumentNumber("123")).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> registerPetService.create(pet));

        assertEquals("Entidad no encontrada: 123", exception.getMessage());
    }

    @Test
    void createWithAlreadyRegisteredPetThrowsException() {
        Pet pet = petWithOwnerDocument("123");
        Pet registeredPet = petWithOwnerDocument("123");
        when(ownerRepositoryPort.findByDocumentNumber("123")).thenReturn(Optional.of(new Owner()));
        when(petRepositoryPort.findByOwnerDocumentNumberAndName("123", "luna"))
                .thenReturn(Optional.of(registeredPet));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> registerPetService.create(pet));

        assertEquals("La mascota: luna ya se encuentra registrada", exception.getMessage());
    }

    @Test
    void createDelegatesToPetUseCaseWithPersistedOwner() {
        Pet pet = petWithOwnerDocument("123");
        Owner owner = new Owner();
        when(ownerRepositoryPort.findByDocumentNumber("123")).thenReturn(Optional.of(owner));
        when(petRepositoryPort.findByOwnerDocumentNumberAndName("123", "luna")).thenReturn(Optional.empty());
        when(petUseCase.createPet(pet)).thenReturn(pet);

        Pet result = registerPetService.create(pet);

        assertEquals(owner, result.getOwner());
    }
}

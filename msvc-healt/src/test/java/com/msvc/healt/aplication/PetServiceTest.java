package com.msvc.healt.aplication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.exeption.EntityNotFoundException;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.models.Pet;
import com.msvc.healt.domain.port.out.OwnerRepositoryPort;
import com.msvc.healt.domain.port.out.PetRepositoryPort;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private PetRepositoryPort petRepositoryPort;

    @Mock
    private OwnerRepositoryPort ownerRepositoryPort;

    @InjectMocks
    private PetService petService;

    @Test
    void createPetSavesPetWithRegistrationDate() {
        Pet pet = pet("luna");
        when(petRepositoryPort.save(pet)).thenReturn(pet);

        Pet result = petService.createPet(pet);

        assertNotNull(result.getRegistrationDate());
    }

    @Test
    void createPetWithNullPetThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> petService.createPet(null));

        assertEquals("La mascota es obligatoria", exception.getMessage());
    }

    @Test
    void searchAllByAgeWithNegativeAgeThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> petService.searchAllByAge(-1));

        assertEquals("La edad no puede ser negativa", exception.getMessage());
    }

    @Test
    void searchAllByAgeReturnsOnlyMatchingPets() {
        Pet twoYearsOld = pet("rocky");
        twoYearsOld.setDateBorn(LocalDate.now().minusYears(2));
        Pet tenYearsOld = pet("luna");
        tenYearsOld.setDateBorn(LocalDate.now().minusYears(10));
        when(petRepositoryPort.findAll()).thenReturn(List.of(tenYearsOld, twoYearsOld));

        List<Pet> result = petService.searchAllByAge(2);

        assertEquals(List.of(twoYearsOld), result);
    }

    @Test
    void searchAllSortsByNameWithNullsLast() {
        Pet withoutName = new Pet();
        Pet zoe = pet("zoe");
        Pet ana = pet("ana");
        when(petRepositoryPort.findAll()).thenReturn(List.of(zoe, withoutName, ana));

        List<Pet> result = petService.searchAll();

        assertEquals(List.of(ana, zoe, withoutName), result);
    }

    @Test
    void updateNameWithUnknownIdThrowsException() {
        when(petRepositoryPort.findById(99L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> petService.updateName(99L, new NormalizedText("luna")));

        assertEquals("Entidad no encontrada: 99", exception.getMessage());
    }

    private Pet pet(String name) {
        Pet pet = new Pet();
        pet.setName(new NormalizedText(name));
        pet.setSpecies(new NormalizedText("perro"));
        pet.setOwner(new Owner());
        return pet;
    }

}

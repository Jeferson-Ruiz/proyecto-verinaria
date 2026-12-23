package com.msvc.healt.infraestructer.adapter.pet.out.persistece;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.models.Pet;
import com.msvc.healt.domain.models.Sex;
import com.msvc.healt.infraestructer.adapter.owner.out.persistence.OwnerEntityJpa;
import com.msvc.healt.infraestructer.adapter.owner.out.persistence.OwnerJpaRepository;

@ExtendWith(MockitoExtension.class)
class PetPersistenceAdapterTest {

    @Mock
    private PetJpaRepository petJpaRepository;

    @Mock
    private OwnerJpaRepository ownerJpaRepository;

    @InjectMocks
    private PetPersistenceAdapter petPersistenceAdapter;

    @Test
    void saveWithNullPetThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> petPersistenceAdapter.save(null));

        assertEquals("La mascota es obligatoria", exception.getMessage());
    }

    @Test
    void saveWithOwnerWithoutIdThrowsException() {
        Pet pet = pet();
        pet.getOwner().setId(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> petPersistenceAdapter.save(pet));

        assertEquals("El propietario debe estar persistido antes de guardar la mascota", exception.getMessage());
    }

    @Test
    void saveReturnsMappedPetName() {
        Pet pet = pet();
        when(ownerJpaRepository.getReferenceById(1L)).thenReturn(ownerEntity());
        when(petJpaRepository.save(any(PetEntityJpa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pet result = petPersistenceAdapter.save(pet);
        
        assertEquals(new NormalizedText("luna"), result.getName());
    }

    @Test
    void findByIdWithUnknownIdReturnsEmpty() {
        when(petJpaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Pet> result = petPersistenceAdapter.findById(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByOwnerDocumentNumberAndNameWithMatchReturnsPet() {
        when(petJpaRepository.findByOwner_DocumentNumerAndName("123", "luna"))
                .thenReturn(Optional.of(petEntity()));

        Optional<Pet> result = petPersistenceAdapter.findByOwnerDocumentNumberAndName("123", "luna");

        assertEquals(1L, result.orElseThrow().getIdPet());
    }

    private OwnerEntityJpa ownerEntity() {
        OwnerEntityJpa entity = new OwnerEntityJpa();
        entity.setId(1L);
        entity.setName("ana");
        entity.setLastName("perez");
        entity.setDocumentType("CC");
        entity.setDocumentNumer("123");
        entity.setEmail("ana@correo.com");
        entity.setNumberPhone("3001234567");
        entity.setStatus(true);
        entity.setRegistrationDate(LocalDate.of(2026, 1, 1));
        return entity;
    }

    private Pet pet() {
        Owner owner = new Owner();
        owner.setId(1L);
        Pet pet = new Pet();
        pet.setName(new NormalizedText("luna"));
        pet.setSpecies(new NormalizedText("perro"));
        pet.setSex(Sex.F);
        pet.setDateBorn(LocalDate.of(2024, 1, 1));
        pet.setOwner(owner);
        pet.setRegistrationDate(LocalDate.of(2026, 1, 1));
        return pet;
    }

    private PetEntityJpa petEntity() {
        PetEntityJpa entity = new PetEntityJpa();
        entity.setIdPet(1L);
        entity.setName("luna");
        entity.setSpecie("perro");
        entity.setSex("F");
        entity.setDateBorn(LocalDate.of(2024, 1, 1));
        entity.setOwner(ownerEntity());
        entity.setRegistrationDate(LocalDate.of(2026, 1, 1));
        return entity;
    }
}

package com.msvc.healt.infraestructer.adapter.pet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.Pet;
import com.msvc.healt.domain.models.Sex;
import com.msvc.healt.domain.port.in.PetUseCase;
import com.msvc.healt.domain.port.in.RegisterPetUseCase;
import com.msvc.healt.domain.port.in.RegisterPetWithOwnerUseCase;
import com.msvc.healt.infraestructer.adapter.pet.in.rest.dto.PetRequestDto;
import com.msvc.healt.infraestructer.adapter.pet.in.rest.dto.PetResponseDto;

@ExtendWith(MockitoExtension.class)
class PetControllerTest {

    @Mock
    private PetUseCase petUseCase;

    @Mock
    private RegisterPetUseCase registerPetUseCase;

    @Mock
    private RegisterPetWithOwnerUseCase registerPetWithOwnerUseCase;

    @InjectMocks
    private PetController petController;

    @Test
    void registerReturnsCreated() {
        PetRequestDto request = new PetRequestDto("luna", "perro", null, Sex.F, LocalDate.of(2024, 1, 1), "123");
        when(registerPetUseCase.create(any(Pet.class))).thenReturn(new Pet());

        ResponseEntity<PetResponseDto> response = petController.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void getAllReturnsOkWithMappedPets() {
        Pet pet = new Pet();
        pet.setName(new NormalizedText("luna"));
        pet.setSpecies(new NormalizedText("perro"));
        when(petUseCase.searchAll()).thenReturn(List.of(pet));

        ResponseEntity<List<PetResponseDto>> response = petController.getAll();

        assertEquals(1, response.getBody().size());
    }

    @Test
    void updateNameReturnsNoContent() {
        ResponseEntity<Void> response = petController.updateName(1L, "luna");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }
}

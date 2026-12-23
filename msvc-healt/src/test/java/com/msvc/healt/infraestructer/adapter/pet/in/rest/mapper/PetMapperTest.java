package com.msvc.healt.infraestructer.adapter.pet.in.rest.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.Pet;
import com.msvc.healt.domain.models.Sex;
import com.msvc.healt.infraestructer.adapter.pet.in.rest.dto.PetRequestDto;
import com.msvc.healt.infraestructer.adapter.pet.in.rest.dto.PetResponseDto;

class PetMapperTest {

    @Test
    void toModelNormalizesName() {
        PetRequestDto dto = new PetRequestDto(" Luna ", " Perro ", null, Sex.F, LocalDate.of(2024, 1, 1), "123");
        Pet pet = PetMapper.toModel(dto);
        assertEquals(new NormalizedText("luna"), pet.getName());
    }

    @Test
    void toModelWithNullBreedKeepsBreedNull() {
        PetRequestDto dto = new PetRequestDto("luna", "perro", null, Sex.F, LocalDate.of(2024, 1, 1), "123");
        Pet pet = PetMapper.toModel(dto);
        assertNull(pet.getBreed());
    }

    @Test
    void toDtoWithNullOwnerKeepsOwnerNull() {
        Pet pet = new Pet();
        PetResponseDto dto = PetMapper.toDto(pet);
        assertNull(dto.owner());
    }
}

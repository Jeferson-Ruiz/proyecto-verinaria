package com.msvc.healt.infraestructer.adapter.pet.in.rest.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import com.msvc.healt.domain.Email;
import com.msvc.healt.domain.models.DocumentType;
import com.msvc.healt.domain.models.Pet;
import com.msvc.healt.domain.models.Sex;
import com.msvc.healt.infraestructer.adapter.pet.in.rest.dto.PetWithOwnerRequestDto;

class PetWithOwnerMapperTest {

    @Test
    void toModelNormalizesOwnerEmail() {
        PetWithOwnerRequestDto.OwnerDataDto ownerData = new PetWithOwnerRequestDto.OwnerDataDto(
                "123", DocumentType.CC, "ana", "perez", " ANA@correo.com ", "3001234567");
        PetWithOwnerRequestDto dto = new PetWithOwnerRequestDto("luna", "perro", null, Sex.F,
                LocalDate.of(2024, 1, 1), ownerData);

        Pet pet = PetWithOwnerMapper.toModel(dto);

        assertEquals(new Email("ana@correo.com"), pet.getOwner().getEmail());
    }
}

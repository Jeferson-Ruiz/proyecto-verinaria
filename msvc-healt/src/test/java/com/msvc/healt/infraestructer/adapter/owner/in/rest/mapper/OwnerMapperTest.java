package com.msvc.healt.infraestructer.adapter.owner.in.rest.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import com.msvc.healt.domain.Email;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.DocumentType;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.infraestructer.adapter.owner.in.rest.dto.owner.OwnerResponseDto;

class OwnerMapperTest {

    @Test
    void toDtoMapsDocumentNumber() {
        Owner owner = new Owner();
        owner.setId(1L);
        owner.setName(new NormalizedText("ana"));
        owner.setLastName(new NormalizedText("perez"));
        owner.setDocumentType(DocumentType.CC);
        owner.setDocumentNumer(new NormalizedNumber("123"));
        owner.setEmail(new Email("ana@correo.com"));
        owner.setNumberPhone(new NormalizedNumber("3001234567"));
        owner.setStatus(true);

        OwnerResponseDto dto = OwnerMapper.toDto(owner);

        assertEquals("123", dto.documentNumer());
    }
}

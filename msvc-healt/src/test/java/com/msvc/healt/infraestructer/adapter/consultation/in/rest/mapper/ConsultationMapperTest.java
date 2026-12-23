package com.msvc.healt.infraestructer.adapter.consultation.in.rest.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.models.Sex;
import com.msvc.healt.infraestructer.adapter.consultation.in.rest.dto.ConsultationRequestDto;
import com.msvc.healt.infraestructer.adapter.consultation.in.rest.dto.ConsultationResponseDto;

class ConsultationMapperTest {

    @Test
    void toModelNormalizesDocumentNumber() {
        ConsultationRequestDto dto = new ConsultationRequestDto("EMP1", "ana", " 123 ", "luna", 2, Sex.M,
                "dolor", null, null);

        Consultation consultation = ConsultationMapper.toModel(dto);

        assertEquals(new NormalizedNumber("123"), consultation.getDocumentNumber());
    }

    @Test
    void toDtoWithNullPetAndOwnerKeepsIdsNull() {
        Consultation consultation = new Consultation();

        ConsultationResponseDto dto = ConsultationMapper.toDto(consultation);

        assertNull(dto.ownerId());
    }
}

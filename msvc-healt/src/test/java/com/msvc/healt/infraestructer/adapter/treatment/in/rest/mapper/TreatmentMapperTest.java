package com.msvc.healt.infraestructer.adapter.treatment.in.rest.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import com.msvc.healt.domain.models.Treatment;
import com.msvc.healt.infraestructer.adapter.treatment.in.rest.dto.TreatmentRequestDto;
import com.msvc.healt.infraestructer.adapter.treatment.in.rest.dto.TreatmentResponseDto;

class TreatmentMapperTest {

    @Test
    void toModelSetsConsultationId() {
        TreatmentRequestDto dto = new TreatmentRequestDto(5L, LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 5), "obs");

        Treatment treatment = TreatmentMapper.toModel(dto);

        assertEquals(5L, treatment.getConsultation().getIdConsultation());
    }

    @Test
    void toDtoWithNullConsultationKeepsConsultationIdNull() {
        Treatment treatment = new Treatment();

        TreatmentResponseDto dto = TreatmentMapper.toDto(treatment);

        assertNull(dto.consultationId());
    }
}

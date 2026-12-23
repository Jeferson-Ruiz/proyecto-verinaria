package com.msvc.healt.infraestructer.adapter.treatment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.models.Treatment;
import com.msvc.healt.domain.port.in.TreatmentUseCase;
import com.msvc.healt.infraestructer.adapter.treatment.in.rest.dto.TreatmentRequestDto;
import com.msvc.healt.infraestructer.adapter.treatment.in.rest.dto.TreatmentResponseDto;

@ExtendWith(MockitoExtension.class)
class TreatmentControllerTest {

    @Mock
    private TreatmentUseCase treatmentUseCase;

    @InjectMocks
    private TreatmentController treatmentController;

    @Test
    void createReturnsCreated() {
        TreatmentRequestDto request = new TreatmentRequestDto(5L, LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 5), "obs");
        when(treatmentUseCase.create(any(Treatment.class))).thenReturn(new Treatment());

        ResponseEntity<TreatmentResponseDto> response = treatmentController.create(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void getByConsultationReturnsOkWithMappedTreatment() {
        Consultation consultation = new Consultation();
        consultation.setIdConsultation(5L);
        Treatment treatment = new Treatment();
        treatment.setConsultation(consultation);
        when(treatmentUseCase.searchByIdConsultation(5L)).thenReturn(treatment);

        ResponseEntity<TreatmentResponseDto> response = treatmentController.getByConsultation(5L);

        assertEquals(5L, response.getBody().consultationId());
    }
}

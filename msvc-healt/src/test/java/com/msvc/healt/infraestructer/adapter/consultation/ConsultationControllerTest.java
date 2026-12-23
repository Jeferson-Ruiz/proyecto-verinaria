package com.msvc.healt.infraestructer.adapter.consultation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.models.Sex;
import com.msvc.healt.domain.port.in.ConsultationUseCase;
import com.msvc.healt.infraestructer.adapter.consultation.in.rest.dto.ConsultationRequestDto;
import com.msvc.healt.infraestructer.adapter.consultation.in.rest.dto.ConsultationResponseDto;

@ExtendWith(MockitoExtension.class)
class ConsultationControllerTest {

    @Mock
    private ConsultationUseCase consultationUseCase;

    @InjectMocks
    private ConsultationController consultationController;

    @Test
    void createReturnsCreated() {
        ConsultationRequestDto request = new ConsultationRequestDto("EMP1", "ana", "123", "luna", 2, Sex.M,
                "dolor", null, null);
        when(consultationUseCase.create(any(Consultation.class))).thenReturn(new Consultation());

        ResponseEntity<ConsultationResponseDto> response = consultationController.create(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void getByPetReturnsOkWithMappedConsultations() {
        Consultation consultation = new Consultation();
        consultation.setIdConsultation(7L);
        when(consultationUseCase.searchByPet("7")).thenReturn(List.of(consultation));

        ResponseEntity<List<ConsultationResponseDto>> response = consultationController.getByPet("7");

        assertEquals(7L, response.getBody().get(0).id());
    }
}

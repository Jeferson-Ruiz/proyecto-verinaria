package com.msvc.healt.aplication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.exeption.EntityNotFoundException;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.models.Treatment;
import com.msvc.healt.domain.port.out.ConsultationRepositoryPort;
import com.msvc.healt.domain.port.out.TreatmentRepositoryPort;

@ExtendWith(MockitoExtension.class)
class TreatmentServiceTest {

    @Mock
    private TreatmentRepositoryPort treatmentRepositoryPort;

    @Mock
    private ConsultationRepositoryPort consultationRepositoryPort;

    @InjectMocks
    private TreatmentService treatmentService;

    private Treatment treatment(Long consultationId) {
        Treatment treatment = new Treatment();
        Consultation consultation = new Consultation();
        consultation.setIdConsultation(consultationId);
        treatment.setConsultation(consultation);
        return treatment;
    }

    @Test
    void createWithNullTreatmentThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> treatmentService.create(null));

        assertEquals("El tratamiento es obligatorio", exception.getMessage());
    }

    @Test
    void createWithoutConsultationIdThrowsException() {
        Treatment treatment = new Treatment();
        treatment.setConsultation(new Consultation());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> treatmentService.create(treatment));

        assertEquals("El id de la consulta es obligatorio", exception.getMessage());
    }

    @Test
    void createWithUnknownConsultationThrowsException() {
        Treatment treatment = treatment(5L);
        when(consultationRepositoryPort.findById(5L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> treatmentService.create(treatment));

        assertEquals("Entidad no encontrada: 5", exception.getMessage());
    }

    @Test
    void createWithExistingTreatmentForConsultationThrowsException() {
        Treatment treatment = treatment(5L);
        when(consultationRepositoryPort.findById(5L)).thenReturn(Optional.of(new Consultation()));
        when(treatmentRepositoryPort.findByIdConsultation(5L)).thenReturn(Optional.of(new Treatment()));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> treatmentService.create(treatment));

        assertEquals("La consulta ya tiene un tratamiento registrado", exception.getMessage());
    }

    @Test
    void createSavesTreatmentWithConsultation() {
        Treatment treatment = treatment(5L);
        Consultation consultation = new Consultation();
        consultation.setIdConsultation(5L);
        when(consultationRepositoryPort.findById(5L)).thenReturn(Optional.of(consultation));
        when(treatmentRepositoryPort.findByIdConsultation(5L)).thenReturn(Optional.empty());
        when(treatmentRepositoryPort.save(treatment)).thenReturn(treatment);

        Treatment result = treatmentService.create(treatment);

        assertEquals(consultation, result.getConsultation());
    }

    @Test
    void searchByIdConsultationWithUnknownIdThrowsException() {
        when(treatmentRepositoryPort.findByIdConsultation(9L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> treatmentService.searchByIdConsultation(9L));

        assertEquals("Entidad no encontrada: 9", exception.getMessage());
    }
}

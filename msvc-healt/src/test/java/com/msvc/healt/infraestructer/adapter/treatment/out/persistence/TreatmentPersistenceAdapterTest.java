package com.msvc.healt.infraestructer.adapter.treatment.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.models.Treatment;
import com.msvc.healt.infraestructer.adapter.consultation.out.persistence.ConsultationEntityJpa;
import com.msvc.healt.infraestructer.adapter.consultation.out.persistence.ConsultationJpaRepository;

@ExtendWith(MockitoExtension.class)
class TreatmentPersistenceAdapterTest {

    @Mock
    private TreatmentJpaRepository treatmentJpaRepository;

    @Mock
    private ConsultationJpaRepository consultationJpaRepository;

    @InjectMocks
    private TreatmentPersistenceAdapter treatmentPersistenceAdapter;

    @Test
    void saveWithNullTreatmentThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> treatmentPersistenceAdapter.save(null));

        assertEquals("El tratamiento es obligatorio", exception.getMessage());
    }

    @Test
    void saveWithConsultationWithoutIdThrowsException() {
        Treatment treatment = new Treatment();
        treatment.setConsultation(new Consultation());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> treatmentPersistenceAdapter.save(treatment));

        assertEquals("La consulta debe estar persistida antes de guardar el tratamiento", exception.getMessage());
    }

    @Test
    void saveReturnsTreatmentWithConsultationId() {
        Treatment treatment = treatment(5L);
        when(consultationJpaRepository.getReferenceById(5L)).thenReturn(consultationEntity(5L));
        when(treatmentJpaRepository.save(any(TreatmentEntityJpa.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Treatment result = treatmentPersistenceAdapter.save(treatment);

        assertEquals(5L, result.getConsultation().getIdConsultation());
    }

    @Test
    void findByIdConsultationWithUnknownIdReturnsEmpty() {
        when(treatmentJpaRepository.findByConsultation_IdConsultation(9L)).thenReturn(Optional.empty());

        Optional<Treatment> result = treatmentPersistenceAdapter.findByIdConsultation(9L);

        assertTrue(result.isEmpty());
    }

    private Treatment treatment(Long consultationId) {
        Consultation consultation = new Consultation();
        consultation.setIdConsultation(consultationId);
        Treatment treatment = new Treatment();
        treatment.setConsultation(consultation);
        return treatment;
    }

    private ConsultationEntityJpa consultationEntity(Long id) {
        ConsultationEntityJpa entity = new ConsultationEntityJpa();
        entity.setIdConsultation(id);
        return entity;
    }
}

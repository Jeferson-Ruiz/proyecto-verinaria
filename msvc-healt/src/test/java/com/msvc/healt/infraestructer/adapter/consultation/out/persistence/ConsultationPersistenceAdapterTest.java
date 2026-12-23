package com.msvc.healt.infraestructer.adapter.consultation.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.models.Sex;
import com.msvc.healt.infraestructer.adapter.owner.out.persistence.OwnerEntityJpa;
import com.msvc.healt.infraestructer.adapter.owner.out.persistence.OwnerJpaRepository;
import com.msvc.healt.infraestructer.adapter.pet.out.persistece.PetJpaRepository;

@ExtendWith(MockitoExtension.class)
class ConsultationPersistenceAdapterTest {

    @Mock
    private ConsultationJpaRepository consultationJpaRepository;

    @Mock
    private OwnerJpaRepository ownerJpaRepository;

    @Mock
    private PetJpaRepository petJpaRepository;

    @InjectMocks
    private ConsultationPersistenceAdapter consultationPersistenceAdapter;

    @Test
    void findByPetIdWithNonNumericIdThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> consultationPersistenceAdapter.findByPetId("abc"));

        assertEquals("El id de la mascota no es válido", exception.getMessage());
    }

    @Test
    void findByPetIdDelegatesToRepository() {
        when(consultationJpaRepository.findByPet_IdPet(7L)).thenReturn(List.of(consultationEntity()));

        List<Consultation> result = consultationPersistenceAdapter.findByPetId("7");

        assertEquals(1, result.size());
    }

    @Test
    void findRangeByDateDelegatesToRepository() {
        LocalDateTime init = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime finish = LocalDateTime.of(2026, 2, 1, 0, 0);
        when(consultationJpaRepository.findByRegistratioDateBetween(init, finish))
                .thenReturn(List.of(consultationEntity()));

        List<Consultation> result = consultationPersistenceAdapter.findRangeByDate(init, finish);

        assertEquals(1, result.size());
    }

    @Test
    void saveReturnsMappedConsultationWhenOptionalFieldsAreNull() {
        Consultation consultation = consultation();
        when(consultationJpaRepository.save(any(ConsultationEntityJpa.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Consultation result = consultationPersistenceAdapter.save(consultation);

        assertNull(result.getEmployeeFullName());
    }

    @Test
    void saveUsesOwnerReferenceWhenOwnerIsPersisted() {
        Consultation consultation = consultation();
        Owner owner = new Owner();
        owner.setId(1L);
        consultation.setOwner(owner);
        when(ownerJpaRepository.getReferenceById(1L)).thenReturn(ownerEntity());
        when(consultationJpaRepository.save(any(ConsultationEntityJpa.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Consultation result = consultationPersistenceAdapter.save(consultation);

        assertEquals(1L, result.getOwner().getId());
    }

    private Consultation consultation() {
        Consultation consultation = new Consultation();
        consultation.setDoctorCode("EMP1");
        consultation.setPersonCharge(new NormalizedText("ana"));
        consultation.setDocumentNumber(new NormalizedNumber("123"));
        consultation.setSex(Sex.M);
        return consultation;
    }

    private ConsultationEntityJpa consultationEntity() {
        ConsultationEntityJpa entity = new ConsultationEntityJpa();
        entity.setIdConsultation(1L);
        return entity;
    }

    private OwnerEntityJpa ownerEntity() {
        OwnerEntityJpa entity = new OwnerEntityJpa();
        entity.setId(1L);
        entity.setName("ana");
        entity.setLastName("perez");
        entity.setDocumentType("CC");
        entity.setDocumentNumer("123");
        entity.setEmail("ana@correo.com");
        entity.setNumberPhone("3001234567");
        entity.setStatus(true);
        entity.setRegistrationDate(LocalDate.of(2026, 1, 1));
        return entity;
    }
}

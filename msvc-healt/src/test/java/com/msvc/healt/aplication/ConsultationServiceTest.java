package com.msvc.healt.aplication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.exeption.EntityNotFoundException;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.models.Pet;
import com.msvc.healt.domain.port.out.ConsultationRepositoryPort;
import com.msvc.healt.domain.port.out.EmployeePort;
import com.msvc.healt.domain.port.out.OwnerRepositoryPort;
import com.msvc.healt.domain.port.out.PetRepositoryPort;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceTest {

    @Mock
    private ConsultationRepositoryPort consultationRepositoryPort;

    @Mock
    private OwnerRepositoryPort ownerRepositoryPort;

    @Mock
    private PetRepositoryPort petRepositoryPort;

    @Mock
    private EmployeePort employeePort;

    @InjectMocks
    private ConsultationService consultationService;

    private Consultation consultation() {
        Consultation consultation = new Consultation();
        consultation.setDoctorCode("EMP1");
        consultation.setDocumentNumber(new NormalizedNumber("123"));
        return consultation;
    }

    private Owner owner() {
        Owner owner = new Owner();
        owner.setDocumentNumer(new NormalizedNumber("123"));
        return owner;
    }

    @Test
    void createWithNullConsultationThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> consultationService.create(null));

        assertEquals("La inforacion de la consulta es obligatoria", exception.getMessage());
    }

    @Test
    void createWithoutDoctorCodeThrowsException() {
        Consultation consultation = new Consultation();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> consultationService.create(consultation));

        assertEquals("El número del empleado responsable es obligatorio", exception.getMessage());
    }

    @Test
    void createWithoutDocumentNumberThrowsException() {
        Consultation consultation = new Consultation();
        consultation.setDoctorCode("EMP1");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> consultationService.create(consultation));

        assertEquals("El número de documento del propietario es obligatorio", exception.getMessage());
    }

    @Test
    void createWithUnknownEmployeeThrowsException() {
        Consultation consultation = consultation();
        when(employeePort.findFullNameByCode("EMP1")).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> consultationService.create(consultation));

        assertEquals("Entidad no encontrada: empleado no enco", exception.getMessage());
    }

    @Test
    void createSavesConsultationWithEmployeeFullName() {
        Consultation consultation = consultation();
        when(employeePort.findFullNameByCode("EMP1")).thenReturn(Optional.of("Dr. House"));
        when(ownerRepositoryPort.findByDocumentNumber("123")).thenReturn(Optional.of(owner()));
        when(consultationRepositoryPort.save(consultation)).thenReturn(consultation);

        Consultation result = consultationService.create(consultation);

        assertEquals(new NormalizedText("dr. house"), result.getEmployeeFullName());
    }

    @Test
    void createAssignsRegisteredPetWhenPetNameMatches() {
        Consultation consultation = consultation();
        consultation.setPetName(new NormalizedText("luna"));
        Pet pet = new Pet();
        when(employeePort.findFullNameByCode("EMP1")).thenReturn(Optional.of("Dr. House"));
        when(ownerRepositoryPort.findByDocumentNumber("123")).thenReturn(Optional.of(owner()));
        when(petRepositoryPort.findByOwnerDocumentNumberAndName("123", "luna")).thenReturn(Optional.of(pet));
        when(consultationRepositoryPort.save(consultation)).thenReturn(consultation);

        Consultation result = consultationService.create(consultation);

        assertEquals(pet, result.getPet());
    }

    @Test
    void searchAllSortsByRegistrationDateWithNullsLast() {
        Consultation withoutDate = new Consultation();
        Consultation later = new Consultation();
        later.setRegistratioDate(LocalDateTime.of(2026, 1, 2, 10, 0));
        Consultation earlier = new Consultation();
        earlier.setRegistratioDate(LocalDateTime.of(2026, 1, 1, 10, 0));
        when(consultationRepositoryPort.findAll()).thenReturn(List.of(withoutDate, later, earlier));

        List<Consultation> result = consultationService.searchAll();

        assertEquals(List.of(earlier, later, withoutDate), result);
    }
}

package com.msvc.healt.aplication;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.exeption.EntityNotFoundException;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.port.in.ConsultationUseCase;
import com.msvc.healt.domain.port.out.ConsultationRepositoryPort;
import com.msvc.healt.domain.port.out.EmployeePort;
import com.msvc.healt.domain.port.out.OwnerRepositoryPort;
import com.msvc.healt.domain.port.out.PetRepositoryPort;

@Service
@Transactional
public class ConsultationService implements ConsultationUseCase {

    private final ConsultationRepositoryPort consultationRepository;
    private final OwnerRepositoryPort ownerRepositoryPort;
    private final PetRepositoryPort petRepositoryPort;
    private final EmployeePort employeePort;

    public ConsultationService(ConsultationRepositoryPort consultationRepository,
            OwnerRepositoryPort ownerRepositoryPort, PetRepositoryPort petRepositoryPort, EmployeePort employeePort) {
        this.consultationRepository = consultationRepository;
        this.ownerRepositoryPort = ownerRepositoryPort;
        this.petRepositoryPort = petRepositoryPort;
        this.employeePort = employeePort;
    }

    @Override
    public Consultation create(Consultation consultation) {
        validateInfoConsultation(consultation);
        consultation.setRegistratioDate(LocalDateTime.now());

        String employeeFullName = getFullName(consultation.getDoctorCode());
        Owner owner = getOwnerByDocumentNumber(consultation.getDocumentNumber().value());

        consultation.setEmployeeFullName(new NormalizedText(employeeFullName));
        consultation.setOwner(owner);

        if (owner != null && consultation.getPetName() != null) {
            petRepositoryPort
                    .findByOwnerDocumentNumberAndName(owner.getDocumentNumer().value(),
                            consultation.getPetName().value())
                    .ifPresent(consultation::setPet);
        }

        return consultationRepository.save(consultation);
    }

    @Override
    public List<Consultation> searchAll() {
        return sortByRegistrationDate(consultationRepository.findAll());
    }

    @Override
    public List<Consultation> searchByPet(String id) {
        return sortByRegistrationDate(consultationRepository.findByPetId(id));
    }

    @Override
    public List<Consultation> searchByOwner(String number) {
        return sortByRegistrationDate(consultationRepository.findByOwnerNumber(number));
    }

    @Override
    public List<Consultation> searchByDate(LocalDate init, LocalDate end) {
        LocalDateTime start = init.atStartOfDay();
        LocalDateTime finish = end == null ? LocalDateTime.now() : end.plusDays(1).atStartOfDay();
        return consultationRepository.findRangeByDate(start, finish);
    }

    // helpers
    private List<Consultation> sortByRegistrationDate(List<Consultation> consultations) {
        return consultations.stream()
                .sorted(Comparator.comparing(Consultation::getRegistratioDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    private Owner getOwnerByDocumentNumber(String getDocumentNumber) {
        return ownerRepositoryPort.findByDocumentNumber(getDocumentNumber)
                .orElse(null);
    }

    private String getFullName(String code) {
        return employeePort.findFullNameByCode(code)
                .orElseThrow(() -> new EntityNotFoundException("empleado no enco"));
    }

    private void validateInfoConsultation(Consultation consultation) {

        if (consultation == null) {
            throw new IllegalArgumentException("La inforacion de la consulta es obligatoria");
        }
        if (consultation.getDoctorCode() == null) {
            throw new IllegalArgumentException("El número del empleado responsable es obligatorio");
        }
        if (consultation.getDocumentNumber() == null) {
            throw new IllegalArgumentException("El número de documento del propietario es obligatorio");
        }
    }

}
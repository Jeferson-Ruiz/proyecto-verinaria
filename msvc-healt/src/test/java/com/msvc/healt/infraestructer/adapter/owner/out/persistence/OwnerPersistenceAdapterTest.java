package com.msvc.healt.infraestructer.adapter.owner.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.Email;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.DocumentType;
import com.msvc.healt.domain.models.Owner;

@ExtendWith(MockitoExtension.class)
class OwnerPersistenceAdapterTest {

    @Mock
    private OwnerJpaRepository ownerJpaRepository;

    @InjectMocks
    private OwnerPersistenceAdapter ownerPersistenceAdapter;

    @Test
    void saveReturnsMappedOwnerEmail() {
        Owner owner = owner();
        when(ownerJpaRepository.save(any(OwnerEntityJpa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Owner result = ownerPersistenceAdapter.save(owner);

        assertEquals(new Email("ana@correo.com"), result.getEmail());
    }

    @Test
    void findByDocumentNumberWithUnknownDocumentReturnsEmpty() {
        when(ownerJpaRepository.findByDocumentNumer("999")).thenReturn(Optional.empty());

        Optional<Owner> result = ownerPersistenceAdapter.findByDocumentNumber("999");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByDocumentNumberReturnsMappedOwner() {
        when(ownerJpaRepository.findByDocumentNumer("123")).thenReturn(Optional.of(ownerEntity()));

        Optional<Owner> result = ownerPersistenceAdapter.findByDocumentNumber("123");

        assertEquals(new NormalizedNumber("123"), result.orElseThrow().getDocumentNumer());
    }

    @Test
    void existsByEmailDelegatesToRepository() {
        when(ownerJpaRepository.existsByEmail("ana@correo.com")).thenReturn(true);

        boolean result = ownerPersistenceAdapter.existsByEmail("ana@correo.com");

        assertTrue(result);
    }

    private Owner owner() {
        Owner owner = new Owner();
        owner.setName(new NormalizedText("ana"));
        owner.setLastName(new NormalizedText("perez"));
        owner.setDocumentType(DocumentType.CC);
        owner.setDocumentNumer(new NormalizedNumber("123"));
        owner.setEmail(new Email("ana@correo.com"));
        owner.setNumberPhone(new NormalizedNumber("3001234567"));
        owner.setStatus(true);
        owner.setRegistrationDate(LocalDate.of(2026, 1, 1));
        return owner;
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

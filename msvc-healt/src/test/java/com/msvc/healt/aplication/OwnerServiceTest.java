package com.msvc.healt.aplication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.msvc.healt.domain.Email;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.exeption.EntityNotFoundException;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.port.out.OwnerRepositoryPort;

@ExtendWith(MockitoExtension.class)
class OwnerServiceTest {

    @Mock
    private OwnerRepositoryPort ownerRepositoryPort;

    @InjectMocks
    private OwnerService ownerService;

    @Test
    void createSavesOwnerWhenDataIsUnique() {
        Owner owner = owner();
        when(ownerRepositoryPort.save(owner)).thenReturn(owner);
        Owner result = ownerService.create(owner);
        assertEquals(owner, result);
        assertNotNull(result);
    }

    @Test
    void createWithDuplicatedDocumentThrowsException() {
        Owner owner = owner();
        when(ownerRepositoryPort.existsByDocumentNumer("123")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> ownerService.create(owner));

        assertEquals("El número de documento ya está registrado", exception.getMessage());
    }

    @Test
    void createWithDuplicatedEmailThrowsException() {
        Owner owner = owner();
        when(ownerRepositoryPort.existsByEmail("ana@correo.com")).thenReturn(true);
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> ownerService.create(owner));
        assertEquals("El email ya está registrado", exception.getMessage());
    }

    @Test
    void searchByDocumentNumberWithUnknownDocumentThrowsException() {
        when(ownerRepositoryPort.findByDocumentNumber("999")).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> ownerService.searchByDocumentNumber("999"));

        assertEquals("Entidad no encontrada: 999", exception.getMessage());
    }

    @Test
    void updatePhoneWithNullNumberThrowsException() {
        Owner owner = owner();
        owner.setNumberPhone(new NormalizedNumber("300"));
        when(ownerRepositoryPort.findById(1L)).thenReturn(Optional.of(owner));

        assertThrows(IllegalArgumentException.class, () -> ownerService.updatePhone(1L, null));

        assertEquals(new NormalizedNumber("300"), owner.getNumberPhone());
    }

    @Test
    void updateStatusUpdatesOwnerStatus() {
        Owner owner = owner();
        when(ownerRepositoryPort.findById(1L)).thenReturn(Optional.of(owner));

        ownerService.updateStatus(1L, true);

        assertTrue(owner.isStatus());
    }

    private Owner owner() {
        Owner owner = new Owner();
        owner.setDocumentNumer(new NormalizedNumber("123"));
        owner.setEmail(new Email("ana@correo.com"));
        return owner;
    }
}

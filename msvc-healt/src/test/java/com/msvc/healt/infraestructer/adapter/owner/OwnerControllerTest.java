package com.msvc.healt.infraestructer.adapter.owner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.msvc.healt.domain.Email;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.DocumentType;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.port.in.OwnerUseCase;
import com.msvc.healt.infraestructer.adapter.owner.in.rest.dto.owner.OwnerResponseDto;

@ExtendWith(MockitoExtension.class)
class OwnerControllerTest {

    @Mock
    private OwnerUseCase ownerUseCase;

    @InjectMocks
    private OwnerController ownerController;

    @Test
    void getByDocumentNumberReturnsOkWithMappedOwner() {
        when(ownerUseCase.searchByDocumentNumber("123")).thenReturn(owner());

        ResponseEntity<OwnerResponseDto> response = ownerController.getByDocumentNumber("123");

        assertEquals("123", response.getBody().documentNumer());
    }

    @Test
    void updateStatusReturnsNoContent() {
        ResponseEntity<Void> response = ownerController.updateStatus(1L, true);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    private Owner owner() {
        Owner owner = new Owner();
        owner.setId(1L);
        owner.setName(new NormalizedText("ana"));
        owner.setLastName(new NormalizedText("perez"));
        owner.setDocumentType(DocumentType.CC);
        owner.setDocumentNumer(new NormalizedNumber("123"));
        owner.setEmail(new Email("ana@correo.com"));
        owner.setNumberPhone(new NormalizedNumber("3001234567"));
        owner.setStatus(true);
        return owner;
    }
}

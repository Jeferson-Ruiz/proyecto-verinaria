package com.msvc.oauth.infraestructure.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.port.in.UpdateAuthUserUseCase;
import com.msvc.oauth.domain.port.in.UpsertAuthUserUseCase;
import com.msvc.oauth.infraestructure.adapter.in.rest.dto.AuthUserRequestDto;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthUserControllerTest {

    @Mock
    private UpsertAuthUserUseCase upsertAuthUser;

    @Mock
    private UpdateAuthUserUseCase updateAuthUser;

    @InjectMocks
    private AuthUserController controller;

    @Test
    void createDelegatesToUpsertUseCase() {
        AuthUserRequestDto request = new AuthUserRequestDto(
                1L,
                "ana@mail.com",
                "hash",
                Set.of(Area.EMPLOYEES),
                true);

        controller.create(request);

        verify(upsertAuthUser).upsert(
                new UpsertAuthUserUseCase.UserData(1L, "ana@mail.com", "hash", Set.of(Area.EMPLOYEES), true));
        assertEquals(request.email(), "ana@mail.com");
        assertNotNull(request);
    }

    @Test
    void updateEmailDelegatesToUpdateUseCase() {
        controller.updateEmail(1L, "new@mail.com");
        verify(updateAuthUser).updateEmail(1L, "new@mail.com");
    }
}

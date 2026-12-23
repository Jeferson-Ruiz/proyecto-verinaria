package com.msvc.oauth.aplication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.models.AuthUser;
import com.msvc.oauth.domain.port.in.UpsertAuthUserUseCase.UserData;
import com.msvc.oauth.domain.port.out.AuthUserRepositoryPort;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpsertAuthUserServiceTest {

    @Mock
    private AuthUserRepositoryPort repository;

    @InjectMocks
    private UpsertAuthUserService service;

    @Test
    void upsertWithNewUserSavesUser() {
        UserData userData = new UserData(1L, "ana@mail.com", "hash", Set.of(Area.EMPLOYEES), true);
        when(repository.findByEmpleadoId(1L)).thenReturn(Optional.empty());
        ArgumentCaptor<AuthUser> savedUser = ArgumentCaptor.forClass(AuthUser.class);

        service.upsert(userData);

        verify(repository).save(savedUser.capture());
        assertEquals("ana@mail.com", savedUser.getValue().getEmail());
        assertTrue(savedUser.getValue().isEnabled());
    }

    @Test
    void upsertWithExistingUserUpdatesFields() {
        AuthUser existingUser = new AuthUser(1L, "old@mail.com", "old-hash", Set.of(Area.HEALTH), false);
        when(repository.findByEmpleadoId(1L)).thenReturn(Optional.of(existingUser));
        UserData userData = new UserData(1L, "new@mail.com", "new-hash", Set.of(Area.ADMIN), true);

        service.upsert(userData);

        assertEquals("new@mail.com", existingUser.getEmail());
        assertEquals(Set.of(Area.ADMIN), existingUser.getAreas());
        assertTrue(existingUser.isEnabled());
        verify(repository).save(existingUser);
    }
}

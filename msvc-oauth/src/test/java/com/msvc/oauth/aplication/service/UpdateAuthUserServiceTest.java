package com.msvc.oauth.aplication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.msvc.oauth.domain.exception.AuthUserNotFoundException;
import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.models.AuthUser;
import com.msvc.oauth.domain.port.out.AuthUserRepositoryPort;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpdateAuthUserServiceTest {

    @Mock
    private AuthUserRepositoryPort repository;

    @InjectMocks
    private UpdateAuthUserService service;

    @Test
    void updateEmailChangesEmail() {
        AuthUser user = new AuthUser(1L, "old@mail.com", "hash", Set.of(Area.EMPLOYEES), true);
        when(repository.findByEmpleadoId(1L)).thenReturn(Optional.of(user));

        service.updateEmail(1L, "new@mail.com");

        assertEquals("new@mail.com", user.getEmail());
        verify(repository).save(user);
    }

    @Test
    void updateAreasChangesAreas() {
        AuthUser user = new AuthUser(1L, "ana@mail.com", "hash", Set.of(Area.EMPLOYEES), true);
        when(repository.findByEmpleadoId(1L)).thenReturn(Optional.of(user));

        service.updateAreas(1L, Set.of(Area.HEALTH, Area.ADMIN));

        assertEquals(Set.of(Area.HEALTH, Area.ADMIN), user.getAreas());
    }

    @Test
    void updateEnabledChangesEnabled() {
        AuthUser user = new AuthUser(1L, "ana@mail.com", "hash", Set.of(Area.EMPLOYEES), true);
        when(repository.findByEmpleadoId(1L)).thenReturn(Optional.of(user));

        service.updateEnabled(1L, false);

        assertFalse(user.isEnabled());
    }

    @Test
    void updateEmailWithUnknownUserThrowsException() {
        when(repository.findByEmpleadoId(99L)).thenReturn(Optional.empty());

        AuthUserNotFoundException exception = assertThrows(AuthUserNotFoundException.class,
                () -> service.updateEmail(99L, "new@mail.com"));

        assertEquals("Usuario no encontrado: 99", exception.getMessage());
    }
}

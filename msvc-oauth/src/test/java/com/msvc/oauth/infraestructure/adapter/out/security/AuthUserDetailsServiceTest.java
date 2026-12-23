package com.msvc.oauth.infraestructure.adapter.out.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
class AuthUserDetailsServiceTest {

    @Mock
    private AuthUserRepositoryPort repository;

    @InjectMocks
    private AuthUserDetailsService service;

    @Test
    void loadUserByUsernameReturnsPrincipal() {
        String email = "ana@mail.com";
        AuthUser user = new AuthUser(1L, email, "hash", Set.of(Area.HEALTH), true);
        when(repository.findByEmail(anyString())).thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername(email);

        assertEquals("ana@mail.com", result.getUsername());
    }

    @Test
    void loadUserByUsernameWithUnknownEmailThrowsException() {
        when(repository.findByEmail("x@mail.com")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("x@mail.com"));

        assertEquals("Usuario no encontrado: x@mail.com", exception.getMessage());
    }
}

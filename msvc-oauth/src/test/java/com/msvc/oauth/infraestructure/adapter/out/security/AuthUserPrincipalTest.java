package com.msvc.oauth.infraestructure.adapter.out.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.models.AuthUser;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class AuthUserPrincipalTest {

    @Test
    void constructorMapsAreasToRoleAuthorities() {
        AuthUser user = new AuthUser(1L, "ana@mail.com", "hash", Set.of(Area.HEALTH, Area.ADMIN), true);

        AuthUserPrincipal principal = new AuthUserPrincipal(user);

        assertEquals(
                Set.of(new SimpleGrantedAuthority("ROLE_HEALTH"), new SimpleGrantedAuthority("ROLE_ADMIN")),
                Set.copyOf(principal.getAuthorities()));
    }

    @Test
    void isEnabledReturnsUserEnabled() {
        AuthUser user = new AuthUser(1L, "ana@mail.com", "hash", Set.of(Area.HEALTH), false);

        AuthUserPrincipal principal = new AuthUserPrincipal(user);

        assertFalse(principal.isEnabled());
    }
}

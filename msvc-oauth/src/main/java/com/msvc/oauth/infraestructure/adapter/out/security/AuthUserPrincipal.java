package com.msvc.oauth.infraestructure.adapter.out.security;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.models.AuthUser;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AuthUserPrincipal implements UserDetails {

    private final AuthUser authUser;
    private final Set<GrantedAuthority> authorities;

    public AuthUserPrincipal(AuthUser authUser) {
        this.authUser = authUser;
        this.authorities = authUser.getAreas().stream()
                .map(AuthUserPrincipal::toAuthority)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static GrantedAuthority toAuthority(Area area) {
        return new SimpleGrantedAuthority("ROLE_" + area.name());
    }

    public Long getEmpleadoId() {
        return authUser.getEmpleadoId();
    }

    public Set<Area> getAreas() {
        return authUser.getAreas();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return authUser.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return authUser.getEmail();
    }

    @Override
    public boolean isEnabled() {
        return authUser.isEnabled();
    }
}

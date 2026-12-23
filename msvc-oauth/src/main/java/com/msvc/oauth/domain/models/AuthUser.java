package com.msvc.oauth.domain.models;

import java.util.Set;

public class AuthUser {

    private Long empleadoId;
    private String email;
    private String passwordHash;
    private Set<Area> areas;
    private boolean enabled;

    public AuthUser(Long empleadoId, String email, String passwordHash, Set<Area> areas, boolean enabled) {
        if (empleadoId == null) {
            throw new IllegalArgumentException("empleadoId  es requerido");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email es requerido");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("passwordHash es requerido");
        }
        if (areas.isEmpty()) {
            throw new IllegalArgumentException("Areas es requerido");
        }

        this.empleadoId = empleadoId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.areas = areas;
        this.enabled = enabled;
    }

    public void changeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email is required");
        }
        this.email = email;
    }

    public void changePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("passwordHash is required");
        }
        this.passwordHash = passwordHash;
    }

    public void changeAreas(Set<Area> areas) {
        if (areas == null) {
            throw new IllegalArgumentException("areas is required");
        }
        this.areas = Set.copyOf(areas);
    }

    public void changeEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Long getEmpleadoId() {
        return empleadoId;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Set<Area> getAreas() {
        return areas;
    }

    public boolean isEnabled() {
        return enabled;
    }
}

package com.msvc.oauth.infraestructure.adapter.out.persistence;

import com.msvc.oauth.domain.models.Area;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.Set;

@Entity
@Table(name = "auth_users")
public class AuthUserJpaEntity {

    @Id
    @Column(name = "empleado_id", nullable = false)
    private Long empleadoId;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "auth_user_areas", joinColumns = @JoinColumn(name = "empleado_id"))
    @Column(name = "area")
    private Set<Area> areas;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    public AuthUserJpaEntity() {
    }

    public Long getEmpleadoId() {
        return empleadoId;
    }

    public void setEmpleadoId(Long empleadoId) {
        this.empleadoId = empleadoId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Set<Area> getAreas() {
        return areas;
    }

    public void setAreas(Set<Area> areas) {
        this.areas = areas;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}

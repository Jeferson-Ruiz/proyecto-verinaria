package com.msvc.oauth.infraestructure.adapter.out.persistence;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.models.AuthUser;
import com.msvc.oauth.domain.port.out.AuthUserRepositoryPort;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Repository;

@Repository
public class AuthUserPersistenceAdapter implements AuthUserRepositoryPort {

    private final AuthUserJpaRepository jpaRepository;

    public AuthUserPersistenceAdapter(AuthUserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AuthUser save(AuthUser user) {
        AuthUserJpaEntity entity = new AuthUserJpaEntity();
        entity.setEmpleadoId(user.getEmpleadoId());
        entity.setEmail(user.getEmail());
        entity.setPasswordHash(user.getPasswordHash());
        entity.setAreas(user.getAreas());
        entity.setEnabled(user.isEnabled());
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<AuthUser> findByEmpleadoId(Long empleadoId) {
        return jpaRepository.findById(empleadoId).map(this::toDomain);
    }

    @Override
    public Optional<AuthUser> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(this::toDomain);
    }

    private AuthUser toDomain(AuthUserJpaEntity entity) {
        Set<Area> areas = entity.getAreas() == null ? Set.of() : entity.getAreas();
        return new AuthUser(
                entity.getEmpleadoId(),
                entity.getEmail(),
                entity.getPasswordHash(),
                areas,
                entity.isEnabled());
    }
}

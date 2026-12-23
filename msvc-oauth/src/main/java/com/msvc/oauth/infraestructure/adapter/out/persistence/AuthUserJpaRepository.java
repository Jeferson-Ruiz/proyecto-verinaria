package com.msvc.oauth.infraestructure.adapter.out.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthUserJpaRepository extends JpaRepository<AuthUserJpaEntity, Long> {
    @EntityGraph(attributePaths = "areas")
    Optional<AuthUserJpaEntity> findByEmail(String email);
}

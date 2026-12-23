package com.msvc.oauth.domain.port.out;

import com.msvc.oauth.domain.models.AuthUser;
import java.util.Optional;

public interface AuthUserRepositoryPort {

    AuthUser save(AuthUser user);

    Optional<AuthUser> findByEmpleadoId(Long empleadoId);

    Optional<AuthUser> findByEmail(String email);
}

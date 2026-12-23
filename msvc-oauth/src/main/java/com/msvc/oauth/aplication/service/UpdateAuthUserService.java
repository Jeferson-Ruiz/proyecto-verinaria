package com.msvc.oauth.aplication.service;

import com.msvc.oauth.domain.exception.AuthUserNotFoundException;
import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.models.AuthUser;
import com.msvc.oauth.domain.port.in.UpdateAuthUserUseCase;
import com.msvc.oauth.domain.port.out.AuthUserRepositoryPort;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateAuthUserService implements UpdateAuthUserUseCase {

    private final AuthUserRepositoryPort repository;

    public UpdateAuthUserService(AuthUserRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void updateEmail(Long empleadoId, String email) {
        AuthUser user = require(empleadoId);
        user.changeEmail(email);
        repository.save(user);
    }

    @Override
    @Transactional
    public void updateAreas(Long empleadoId, Set<Area> areas) {
        AuthUser user = require(empleadoId);
        user.changeAreas(areas);
        repository.save(user);
    }

    @Override
    @Transactional
    public void updateEnabled(Long empleadoId, boolean enabled) {
        AuthUser user = require(empleadoId);
        user.changeEnabled(enabled);
        repository.save(user);
    }

    private AuthUser require(Long empleadoId) {
        return repository.findByEmpleadoId(empleadoId)
                .orElseThrow(() -> new AuthUserNotFoundException(empleadoId));
    }
}

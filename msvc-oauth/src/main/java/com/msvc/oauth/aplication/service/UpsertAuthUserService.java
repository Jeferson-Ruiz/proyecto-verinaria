package com.msvc.oauth.aplication.service;

import com.msvc.oauth.domain.models.AuthUser;
import com.msvc.oauth.domain.port.in.UpsertAuthUserUseCase;
import com.msvc.oauth.domain.port.out.AuthUserRepositoryPort;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpsertAuthUserService implements UpsertAuthUserUseCase {

    private final AuthUserRepositoryPort repository;

    public UpsertAuthUserService(AuthUserRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void upsert(UserData userData) {
        Optional<AuthUser> foundUser = repository.findByEmpleadoId(userData.empleadoId());
        if (foundUser.isEmpty()) {
            repository.save(new AuthUser(
                    userData.empleadoId(),
                    userData.email(),
                    userData.passwordHash(),
                    userData.areas(),
                    userData.enabled()));
            return;
        }

        AuthUser user = foundUser.get();
        user.changeEmail(userData.email());
        user.changePasswordHash(userData.passwordHash());
        user.changeAreas(userData.areas());
        user.changeEnabled(userData.enabled());
        repository.save(user);
    }

}

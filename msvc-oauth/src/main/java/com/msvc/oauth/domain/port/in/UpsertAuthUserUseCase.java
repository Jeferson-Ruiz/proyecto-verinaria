package com.msvc.oauth.domain.port.in;

import com.msvc.oauth.domain.models.Area;
import java.util.Set;

public interface UpsertAuthUserUseCase {

    void upsert(UserData userData);

    record UserData(Long empleadoId, String email, String passwordHash, Set<Area> areas, boolean enabled) {
    }
}
package com.msvc.oauth.domain.port.in;

import com.msvc.oauth.domain.models.Area;
import java.util.Set;

public interface UpdateAuthUserUseCase {

    void updateEmail(Long empleadoId, String email);

    void updateAreas(Long empleadoId, Set<Area> areas);

    void updateEnabled(Long empleadoId, boolean enabled);
}

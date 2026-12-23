package com.msvc.oauth.infraestructure.adapter.in.rest.dto;

import com.msvc.oauth.domain.models.Area;
import java.util.Set;

public record AuthUserRequestDto(
        Long empleadoId,
        String email,
        String passwordHash,
        Set<Area> areas,
        boolean enabled) {
}

package com.msvc.oauth.infraestructure.adapter.in.rest;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.port.in.UpdateAuthUserUseCase;
import com.msvc.oauth.domain.port.in.UpsertAuthUserUseCase;
import com.msvc.oauth.infraestructure.adapter.in.rest.dto.AuthUserRequestDto;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth-user")
public class AuthUserController {

    private final UpsertAuthUserUseCase upsertAuthUser;
    private final UpdateAuthUserUseCase updateAuthUser;

    public AuthUserController(UpsertAuthUserUseCase upsertAuthUser, UpdateAuthUserUseCase updateAuthUser) {
        this.upsertAuthUser = upsertAuthUser;
        this.updateAuthUser = updateAuthUser;
    }

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody AuthUserRequestDto request) {
        upsertAuthUser.upsert(new UpsertAuthUserUseCase.UserData(
                request.empleadoId(),
                request.email(),
                request.passwordHash(),
                request.areas(),
                request.enabled()));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/update-email/{empleadoId}")
    public ResponseEntity<Void> updateEmail(@PathVariable Long empleadoId, @RequestBody String email) {
        updateAuthUser.updateEmail(empleadoId, email);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/update-areas/{empleadoId}")
    public ResponseEntity<Void> updateAreas(@PathVariable Long empleadoId, @RequestBody Set<Area> areas) {
        updateAuthUser.updateAreas(empleadoId, areas);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/update-enabled/{empleadoId}")
    public ResponseEntity<Void> updateEnabled(@PathVariable Long empleadoId, @RequestBody boolean enabled) {
        updateAuthUser.updateEnabled(empleadoId, enabled);
        return ResponseEntity.noContent().build();
    }
}

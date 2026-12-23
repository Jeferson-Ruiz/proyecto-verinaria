package com.msvc.oauth.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.models.AuthUser;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthUserPersistenceAdapterTest {

    @Mock
    private AuthUserJpaRepository jpaRepository;

    @InjectMocks
    private AuthUserPersistenceAdapter userPersistenceAdapter;

    @Test
    void saveMapsUserToEntity() {
        AuthUser user = new AuthUser(1L, "ana@mail.com", "hash", Set.of(Area.HEALTH), true);

        when(jpaRepository.save(any(AuthUserJpaEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<AuthUserJpaEntity> savedEntity = ArgumentCaptor.forClass(AuthUserJpaEntity.class);

        userPersistenceAdapter.save(user);

        verify(jpaRepository).save(savedEntity.capture());
        assertEquals(Set.of(Area.HEALTH), savedEntity.getValue().getAreas());
        assertEquals("ana@mail.com", savedEntity.getValue().getEmail());
    }

    @Test
    void findByEmpleadoIdReturnsMappedUser() {
        AuthUserJpaEntity entity = new AuthUserJpaEntity();
        entity.setEmpleadoId(1L);
        entity.setEmail("ana@mail.com");
        entity.setPasswordHash("hash");
        entity.setAreas(Set.of(Area.HEALTH));
        entity.setEnabled(true);
        when(jpaRepository.findById(1L)).thenReturn(Optional.of(entity));

        Optional<AuthUser> result = userPersistenceAdapter.findByEmpleadoId(1L);

        assertEquals("ana@mail.com", result.orElseThrow().getEmail());
    }

    @Test
    void findByEmpleadoIdWithUnknownIdReturnsEmpty() {
        when(jpaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<AuthUser> result = userPersistenceAdapter.findByEmpleadoId(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByEmailReturnsMappedUser() {
        AuthUserJpaEntity entity = new AuthUserJpaEntity();
        entity.setEmpleadoId(1L);
        entity.setEmail("ana@mail.com");
        entity.setPasswordHash("hash");
        entity.setAreas(Set.of(Area.ADMIN));
        entity.setEnabled(true);
        when(jpaRepository.findByEmail("ana@mail.com")).thenReturn(Optional.of(entity));

        Optional<AuthUser> result = userPersistenceAdapter.findByEmail("ana@mail.com");

        assertEquals(Set.of(Area.ADMIN), result.orElseThrow().getAreas());
    }
}

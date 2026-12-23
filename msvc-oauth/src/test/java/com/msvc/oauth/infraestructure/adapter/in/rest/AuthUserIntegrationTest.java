package com.msvc.oauth.infraestructure.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.infraestructure.adapter.in.rest.dto.AuthUserRequestDto;
import com.msvc.oauth.infraestructure.adapter.out.persistence.AuthUserJpaEntity;
import com.msvc.oauth.infraestructure.adapter.out.persistence.AuthUserJpaRepository;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class AuthUserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthUserJpaRepository authUserJpaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createAuthUserPersistsUser() throws Exception {
        AuthUserRequestDto request = new AuthUserRequestDto(
                1L,
                "ana@mail.com",
                "hash",
                Set.of(Area.EMPLOYEES),
                true);

        mockMvc.perform(post("/auth-user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        assertEquals("ana@mail.com", authUserJpaRepository.findById(1L).orElseThrow().getEmail());
    }

    @Test
    void updateEmailChangesStoredEmail() throws Exception {
        AuthUserJpaEntity user = new AuthUserJpaEntity();
        user.setEmpleadoId(1L);
        user.setEmail("old@mail.com");
        user.setPasswordHash("hash");
        user.setAreas(Set.of(Area.EMPLOYEES));
        user.setEnabled(true);
        authUserJpaRepository.save(user);

        mockMvc.perform(patch("/auth-user/update-email/1")
                .contentType(MediaType.TEXT_PLAIN)
                .content("new@mail.com"));

        assertEquals("new@mail.com", authUserJpaRepository.findById(1L).orElseThrow().getEmail());
    }

    @Test
    void updateAreasReplacesStoredAreas() throws Exception {
        AuthUserJpaEntity user = new AuthUserJpaEntity();
        user.setEmpleadoId(1L);
        user.setEmail("ana@mail.com");
        user.setPasswordHash("hash");
        user.setAreas(Set.of(Area.EMPLOYEES));
        user.setEnabled(true);
        authUserJpaRepository.save(user);

        mockMvc.perform(patch("/auth-user/update-areas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[\"HUMAN_RESOURCES\"]"));

        assertEquals(Set.of(Area.HUMAN_RESOURCES), authUserJpaRepository.findById(1L).orElseThrow().getAreas());
    }

    @Test
    void updateEnabledDisablesStoredUser() throws Exception {
        AuthUserJpaEntity user = new AuthUserJpaEntity();
        user.setEmpleadoId(1L);
        user.setEmail("ana@mail.com");
        user.setPasswordHash("hash");
        user.setAreas(Set.of(Area.EMPLOYEES));
        user.setEnabled(true);
        authUserJpaRepository.save(user);

        mockMvc.perform(patch("/auth-user/update-enabled/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("false"));

        assertEquals(false, authUserJpaRepository.findById(1L).orElseThrow().isEnabled());
    }
}

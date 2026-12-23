package com.msvc.oauth.infraestructure.adapter.in.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.port.in.UpdateAuthUserUseCase;
import com.msvc.oauth.domain.port.in.UpsertAuthUserUseCase;
import com.msvc.oauth.infraestructure.adapter.in.rest.dto.AuthUserRequestDto;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(AuthUserController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthUserControllerIntegrationTest {

    @MockitoBean
    private UpsertAuthUserUseCase upsertAuthUser;

    @MockitoBean
    private UpdateAuthUserUseCase updateAuthUser;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createReturnsNoContent() throws Exception {
        AuthUserRequestDto request = new AuthUserRequestDto(
                1L,
                "ana@mail.com",
                "hash",
                Set.of(Area.EMPLOYEES),
                true);

        ResultActions result = mockMvc.perform(post("/auth-user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        result.andExpect(status().isNoContent());
    }

    @Test
    void updateEmailReturnsNoContent() throws Exception {
        ResultActions result = mockMvc.perform(patch("/auth-user/update-email/1")
                .contentType(MediaType.TEXT_PLAIN)
                .content("new@mail.com"));

        result.andExpect(status().isNoContent());
    }

    @Test
    void updateAreasReturnsNoContent() throws Exception {
        String request = """
                ["HUMAN_RESOURCES"]
                """;

        ResultActions result = mockMvc.perform(patch("/auth-user/update-areas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request));

        result.andExpect(status().isNoContent());
    }

    @Test
    void updateEnabledReturnsNoContent() throws Exception {
        ResultActions result = mockMvc.perform(patch("/auth-user/update-enabled/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("false"));

        result.andExpect(status().isNoContent());
    }
}

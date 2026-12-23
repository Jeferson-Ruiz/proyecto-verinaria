package com.msvc.healt.infraestructer.adapter.pet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.Pet;
import com.msvc.healt.domain.port.in.PetUseCase;
import com.msvc.healt.domain.port.in.RegisterPetUseCase;
import com.msvc.healt.domain.port.in.RegisterPetWithOwnerUseCase;

@WebMvcTest(controllers = PetController.class, excludeAutoConfiguration = {
        OAuth2ClientWebSecurityAutoConfiguration.class,
        OAuth2ResourceServerWebSecurityAutoConfiguration.class })
@AutoConfigureMockMvc(addFilters = false)
class PetControllerIntegrationTest {

    @MockitoBean
    private PetUseCase petUseCase;

    @MockitoBean
    private RegisterPetUseCase registerPetUseCase;

    @MockitoBean
    private RegisterPetWithOwnerUseCase registerPetWithOwnerUseCase;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllReturnsPetList() throws Exception {
        Pet pet = new Pet();
        pet.setName(new NormalizedText("luna"));
        pet.setSpecies(new NormalizedText("perro"));
        when(petUseCase.searchAll()).thenReturn(List.of(pet));

        ResultActions result = mockMvc.perform(get("/pet"));

        result.andExpect(jsonPath("$[0].name").value("luna"));
    }

    @Test
    void registerReturnsCreated() throws Exception {
        Pet pet = new Pet();
        pet.setName(new NormalizedText("luna"));
        pet.setSpecies(new NormalizedText("perro"));
        when(registerPetUseCase.create(any(Pet.class))).thenReturn(pet);

        ResultActions result = mockMvc.perform(post("/pet")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"luna","species":"perro","sex":"F","dateBorn":"2024-01-01","ownerDocumentNumber":"123"}
                        """));

        result.andExpect(status().isCreated());
    }
}

package com.msvc.healt.infraestructer.adapter.consultation;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.port.in.ConsultationUseCase;

@WebMvcTest(controllers = ConsultationController.class, excludeAutoConfiguration = {
        OAuth2ClientWebSecurityAutoConfiguration.class,
        OAuth2ResourceServerWebSecurityAutoConfiguration.class })
@AutoConfigureMockMvc(addFilters = false)
class ConsultationControllerIntegrationTest {

    @MockitoBean
    private ConsultationUseCase consultationUseCase;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getByPetReturnsConsultations() throws Exception {
        Consultation consultation = new Consultation();
        consultation.setPetName(new NormalizedText("luna"));
        when(consultationUseCase.searchByPet("1")).thenReturn(List.of(consultation));

        ResultActions result = mockMvc.perform(get("/consultation/pet").param("id", "1"));

        result.andExpect(jsonPath("$[0].petName").value("luna"));
    }
}

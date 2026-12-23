package com.msvc.healt.infraestructer.adapter.treatment;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import com.msvc.healt.domain.models.Consultation;
import com.msvc.healt.domain.models.Treatment;
import com.msvc.healt.domain.port.in.TreatmentUseCase;

@WebMvcTest(controllers = TreatmentController.class, excludeAutoConfiguration = {
        OAuth2ClientWebSecurityAutoConfiguration.class,
        OAuth2ResourceServerWebSecurityAutoConfiguration.class })
@AutoConfigureMockMvc(addFilters = false)
class TreatmentControllerIntegrationTest {

    @MockitoBean
    private TreatmentUseCase treatmentUseCase;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getByConsultationReturnsTreatment() throws Exception {
        Consultation consultation = new Consultation();
        consultation.setIdConsultation(1L);
        Treatment treatment = new Treatment(1L, LocalDateTime.now(), LocalDate.now(), LocalDate.now().plusDays(3),
                "reposo", consultation);
        when(treatmentUseCase.searchByIdConsultation(1L)).thenReturn(treatment);

        ResultActions result = mockMvc.perform(get("/treatment/consultation/1"));

        result.andExpect(jsonPath("$.observations").value("reposo"));
    }
}

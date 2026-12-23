package com.msvc.healt.infraestructer.adapter.owner;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import com.msvc.healt.domain.Email;
import com.msvc.healt.domain.NormalizedNumber;
import com.msvc.healt.domain.NormalizedText;
import com.msvc.healt.domain.models.DocumentType;
import com.msvc.healt.domain.models.Owner;
import com.msvc.healt.domain.port.in.OwnerUseCase;

@WebMvcTest(controllers = OwnerController.class, excludeAutoConfiguration = {
        OAuth2ClientWebSecurityAutoConfiguration.class,
        OAuth2ResourceServerWebSecurityAutoConfiguration.class })
@AutoConfigureMockMvc(addFilters = false)
class OwnerControllerIntegrationTest {

    @MockitoBean
    private OwnerUseCase ownerUseCase;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getByDocumentReturnsOwnerData() throws Exception {
        Owner owner = new Owner(1L, new NormalizedText("juan"), new NormalizedText("perez"), DocumentType.CC,
                new NormalizedNumber("123"), new Email("juan@example.com"), new NormalizedNumber("3001234567"),
                true, null, null);
        when(ownerUseCase.searchByDocumentNumber(anyString())).thenReturn(owner);

        ResultActions result = mockMvc.perform(get("/owner/document").param("document", "123"));

        result.andExpect(jsonPath("$.name").value("juan"));
    }
}

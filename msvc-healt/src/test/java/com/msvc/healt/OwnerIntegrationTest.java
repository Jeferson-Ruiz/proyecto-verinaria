package com.msvc.healt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import java.time.LocalDate;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import com.msvc.healt.infraestructer.adapter.owner.out.persistence.OwnerEntityJpa;
import com.msvc.healt.infraestructer.adapter.owner.out.persistence.OwnerJpaRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class OwnerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OwnerJpaRepository ownerJpaRepository;

    @Test
    @Transactional
    void getByDocumentReturnsStoredOwner() throws Exception {
        String documentNumber = String.valueOf(System.nanoTime());
        ownerJpaRepository.saveAndFlush(new OwnerEntityJpa(null, "juan", "perez", "CC", documentNumber,
                "juan@example.com", "3001234567", true, new HashSet<>(), LocalDate.now()));

        ResultActions result = mockMvc.perform(get("/owner/document").param("document", documentNumber));

        result.andExpect(jsonPath("$.documentNumer").value(documentNumber));
    }
}

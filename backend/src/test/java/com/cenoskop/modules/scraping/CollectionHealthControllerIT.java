package com.cenoskop.modules.scraping;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cenoskop.TestcontainersConfiguration;
import com.cenoskop.modules.scraping.domain.CollectionHealth;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class CollectionHealthControllerIT {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 2);

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CollectionHealthService service;

    @Test
    void healthy_collection_returns_200() throws Exception {
        when(service.check()).thenReturn(new CollectionReport(CollectionHealth.OK, TODAY, 195120));

        mockMvc.perform(get("/api/health/collection"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.health").value("OK"))
                .andExpect(jsonPath("$.day").value("2027-01-02"))
                .andExpect(jsonPath("$.productsSaved").value(195120));
    }

    @Test
    void missing_collection_returns_503() throws Exception {
        when(service.check()).thenReturn(new CollectionReport(CollectionHealth.MISSING, TODAY.minusDays(1), 195120));

        mockMvc.perform(get("/api/health/collection"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("COLLECTION_MISSING"));
    }
}

package com.cenoskop.core.health;

import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cenoskop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class) // a real Postgres for this test
@SpringBootTest // the whole application
@AutoConfigureMockMvc // MockMvc sends requests to our controllers without starting a server
class HealthControllerIT {

    // In tests, field injection is fine: JUnit creates the class, not us.
    @Autowired
    MockMvc mockMvc;

    @MockitoSpyBean
    DatabaseHealth databaseHealth;

    @Test
    void reports_ok_when_the_database_answers() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.backend").value("OK"))
                .andExpect(jsonPath("$.database").value("OK"));
    }

    // TODO (Ivo): reports_503_when_the_database_does_not_answer
    @Test
    void reports_503_when_the_database_does_not_answer() throws Exception {
        doThrow(new DataAccessResourceFailureException("down"))
                .when(databaseHealth)
                .check();
        // TODO (Ivo): How to simulate a database failure? Stop the container? Use a mock?
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("DATABASE_UNAVAILABLE"));
    }
}

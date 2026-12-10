package com.portfolio.pocketwise.dashboard;

import com.portfolio.pocketwise.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class DashboardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("returns every dashboard block for the requested month")
    void dashboard() throws Exception {
        mockMvc.perform(get("/api/dashboard").param("month", "2095-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("2095-08"))
                .andExpect(jsonPath("$.balance.total").exists())
                .andExpect(jsonPath("$.summary.from").value("2095-08-01"))
                .andExpect(jsonPath("$.budget.lines", hasSize(3)))
                .andExpect(jsonPath("$.evolution", hasSize(6)))
                .andExpect(jsonPath("$.evolution[0].month").value("2095-03"))
                .andExpect(jsonPath("$.alerts").isArray());
    }

    @Test
    @DisplayName("returns 400 for an invalid month")
    void invalidMonth() throws Exception {
        mockMvc.perform(get("/api/dashboard").param("month", "2095-13"))
                .andExpect(status().isBadRequest());
    }
}

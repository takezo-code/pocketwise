package com.portfolio.pocketwise.budget;

import com.portfolio.pocketwise.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class BudgetIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("lists the presets, with CUSTOM having no fixed percentages")
    void listsPresets() throws Exception {
        mockMvc.perform(get("/api/budget/presets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].label").value("50/30/20"))
                .andExpect(jsonPath("$[3].preset").value("CUSTOM"))
                .andExpect(jsonPath("$[3].needsPercent").doesNotExist());
    }

    @Test
    @DisplayName("onboarding with a preset uses the preset percentages")
    void savesPreset() throws Exception {
        mockMvc.perform(put("/api/budget/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "monthlyIncome": 5000, "initialBalance": 1000, "preset": "SEVENTY_TWENTY_TEN",
                                  "needsPercent": 1, "wantsPercent": 1, "savingsPercent": 98 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.needsPercent").value(70))
                .andExpect(jsonPath("$.savingsPercent").value(10))
                .andExpect(jsonPath("$.onboardingCompleted").value(true));
    }

    @Test
    @DisplayName("a custom plan must add up to 100%")
    void customPlan() throws Exception {
        mockMvc.perform(put("/api/budget/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "monthlyIncome": 5000, "initialBalance": 1000, "preset": "CUSTOM",
                                  "needsPercent": 40, "wantsPercent": 30, "savingsPercent": 20 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Os percentuais do orçamento precisam somar 100"));

        mockMvc.perform(put("/api/budget/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "monthlyIncome": 5000, "initialBalance": 1000, "preset": "CUSTOM",
                                  "needsPercent": 45, "wantsPercent": 25, "savingsPercent": 30 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.savingsPercent").value(30));
    }
}

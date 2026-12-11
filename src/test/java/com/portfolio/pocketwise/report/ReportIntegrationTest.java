package com.portfolio.pocketwise.report;

import com.portfolio.pocketwise.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ReportIntegrationTest {

    private static boolean seeded;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void seed() throws Exception {
        if (seeded) {
            return;
        }
        long food = category("Report Food", "EXPENSE", "\"NEEDS\"");
        long fun = category("Report Fun", "EXPENSE", "\"WANTS\"");
        long pay = category("Report Pay", "INCOME", "null");
        entry("Paycheck", "4000.00", "2096-04-05", pay);
        entry("Market", "750.00", "2096-04-10", food);
        entry("Cinema", "250.00", "2096-04-12", fun);
        entry("Outside period", "999.00", "2096-05-01", fun);
        seeded = true;
    }

    @Test
    @DisplayName("summarizes only the requested period")
    void summary() throws Exception {
        mockMvc.perform(get("/api/reports/summary").param("from", "2096-04-01").param("to", "2096-04-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.income").value(4000.00))
                .andExpect(jsonPath("$.expenses").value(1000.00))
                .andExpect(jsonPath("$.savingsRate").value(75))
                .andExpect(jsonPath("$.expensesByCategory", hasSize(2)))
                .andExpect(jsonPath("$.expensesByCategory[0].name").value("Report Food"))
                .andExpect(jsonPath("$.expensesByCategory[0].percentage").value(75));
    }

    @Test
    @DisplayName("downloads the same summary as a CSV attachment")
    void csv() throws Exception {
        mockMvc.perform(get("/api/reports/summary.csv").param("from", "2096-04-01").param("to", "2096-04-30"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(header().string("Content-Disposition",
                        containsString("pocketwise-report-2096-04-01-to-2096-04-30.csv")))
                .andExpect(content().string(containsString("Report Food,Necessidade,750.00,75")));
    }

    @Test
    @DisplayName("downloads the summary as a PDF attachment")
    void pdf() throws Exception {
        byte[] pdf = mockMvc.perform(get("/api/reports/summary.pdf").param("from", "2096-04-01").param("to", "2096-04-30"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", containsString(".pdf")))
                .andReturn().getResponse().getContentAsByteArray();

        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    private long category(String name, String type, String group) throws Exception {
        String json = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "%s", "type": "%s", "budgetGroup": %s }
                                """.formatted(name, type, group)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get("id").asLong();
    }

    private void entry(String description, String amount, String date, long categoryId) throws Exception {
        mockMvc.perform(post("/api/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "description": "%s", "amount": %s, "date": "%s", "categoryId": %d }
                                """.formatted(description, amount, date, categoryId)))
                .andExpect(status().isCreated());
    }
}

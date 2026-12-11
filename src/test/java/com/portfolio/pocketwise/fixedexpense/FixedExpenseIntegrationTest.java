package com.portfolio.pocketwise.fixedexpense;

import com.portfolio.pocketwise.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class FixedExpenseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("creates, edits, pays once per month and deletes a fixed expense")
    void fullCycle() throws Exception {
        long category = createCategory("Fixed Test Games", "WANTS");

        long id = idOf(mockMvc.perform(post("/api/fixed-expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Game subscription", "expectedAmount": 70, "dueDay": 5, "categoryId": %d }
                                """.formatted(category)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());

        mockMvc.perform(put("/api/fixed-expenses/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Game subscription", "expectedAmount": 75, "dueDay": 31, "categoryId": %d }
                                """.formatted(category)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dueDay").value(31));

        mockMvc.perform(get("/api/fixed-expenses/month").param("month", "2021-02"))
                .andExpect(jsonPath("$[?(@.id == %d)].status".formatted(id)).value("OVERDUE"))
                .andExpect(jsonPath("$[?(@.id == %d)].dueDate".formatted(id)).value("2021-02-28"));

        String payment = """
                { "month": "2021-02", "amount": 79.90, "paidOn": "2021-02-27" }
                """;
        mockMvc.perform(post("/api/fixed-expenses/{id}/payments", id)
                        .contentType(MediaType.APPLICATION_JSON).content(payment))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(79.90))
                .andExpect(jsonPath("$.fixedExpenseId").value(id));

        mockMvc.perform(post("/api/fixed-expenses/{id}/payments", id)
                        .contentType(MediaType.APPLICATION_JSON).content(payment))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/fixed-expenses/month").param("month", "2021-02"))
                .andExpect(jsonPath("$[?(@.id == %d)].status".formatted(id)).value("PAID"))
                .andExpect(jsonPath("$[?(@.id == %d)].paidAmount".formatted(id)).value(79.90));

        mockMvc.perform(delete("/api/fixed-expenses/{id}", id)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/entries").param("from", "2021-02-01").param("to", "2021-02-28"))
                .andExpect(jsonPath("$[?(@.description == 'Game subscription')].fixedExpenseId")
                .value(contains(nullValue())));
    }

    @Test
    @DisplayName("refuses an income category for a fixed expense")
    void needsExpenseCategory() throws Exception {
        long income = idOf(mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Fixed Test Income", "type": "INCOME" }
                                """))
                .andReturn().getResponse().getContentAsString());

        mockMvc.perform(post("/api/fixed-expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Wrong", "expectedAmount": 10, "dueDay": 1, "categoryId": %d }
                                """.formatted(income)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Um gasto fixo precisa de uma categoria de despesa"));
    }

    @Test
    @DisplayName("validates the due day range")
    void validatesDueDay() throws Exception {
        mockMvc.perform(post("/api/fixed-expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Bad day", "expectedAmount": 10, "dueDay": 32, "categoryId": 1 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.dueDay").value("Use um dia entre 1 e 31"));
    }

    private long createCategory(String name, String group) throws Exception {
        return idOf(mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "%s", "type": "EXPENSE", "budgetGroup": "%s" }
                                """.formatted(name, group)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());
    }

    private long idOf(String json) {
        return objectMapper.readTree(json).get("id").asLong();
    }
}

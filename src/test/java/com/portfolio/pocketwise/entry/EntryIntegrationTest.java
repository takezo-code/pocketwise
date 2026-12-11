package com.portfolio.pocketwise.entry;

import com.portfolio.pocketwise.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class EntryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("records entries and filters them by period and type")
    void recordsAndFilters() throws Exception {
        long expenseCategory = createCategory("Entry Test Expense", "EXPENSE", "\"WANTS\"");
        long incomeCategory = createCategory("Entry Test Income", "INCOME", "null");

        createEntry("Concert", "120.50", "2098-05-10", expenseCategory);
        createEntry("Bonus", "900.00", "2098-05-20", incomeCategory);
        createEntry("Next month", "10.00", "2098-06-01", expenseCategory);

        mockMvc.perform(get("/api/entries").param("from", "2098-05-01").param("to", "2098-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].description").value("Bonus"))
                .andExpect(jsonPath("$[1].type").value("EXPENSE"));

        mockMvc.perform(get("/api/entries")
                        .param("from", "2098-05-01").param("to", "2098-05-31").param("type", "EXPENSE"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].category.name").value("Entry Test Expense"));
    }

    @Test
    @DisplayName("refuses to delete a category that has entries")
    void protectsUsedCategory() throws Exception {
        long category = createCategory("Entry Test Used", "EXPENSE", "\"NEEDS\"");
        createEntry("Doctor", "200.00", "2098-07-01", category);

        mockMvc.perform(delete("/api/categories/{id}", category))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("A categoria 'Entry Test Used' tem lançamentos e não pode ser excluída"));
    }

    @Test
    @DisplayName("validates amount, date and category")
    void validates() throws Exception {
        mockMvc.perform(post("/api/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "description": "Bad", "amount": -5 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").value("Precisa ser maior que zero"))
                .andExpect(jsonPath("$.errors.date").exists())
                .andExpect(jsonPath("$.errors.categoryId").exists());
    }

    @Test
    @DisplayName("returns 400 when 'from' is after 'to'")
    void invalidPeriod() throws Exception {
        mockMvc.perform(get("/api/entries").param("from", "2098-05-31").param("to", "2098-05-01"))
                .andExpect(status().isBadRequest());
    }

    private long createCategory(String name, String type, String group) throws Exception {
        String body = """
                { "name": "%s", "type": "%s", "budgetGroup": %s }
                """.formatted(name, type, group);
        return idOf(mockMvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());
    }

    private void createEntry(String description, String amount, String date, long categoryId) throws Exception {
        String body = """
                { "description": "%s", "amount": %s, "date": "%s", "categoryId": %d }
                """.formatted(description, amount, date, categoryId);
        mockMvc.perform(post("/api/entries").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    private long idOf(String json) {
        JsonNode node = objectMapper.readTree(json);
        return node.get("id").asLong();
    }
}

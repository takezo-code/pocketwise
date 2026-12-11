package com.portfolio.pocketwise.category;

import com.portfolio.pocketwise.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CategoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("lists the seeded income categories without a budget group")
    void listsSeededIncome() throws Exception {
        mockMvc.perform(get("/api/categories").param("type", "INCOME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Salário")))
                .andExpect(jsonPath("$[0].budgetGroup").doesNotExist());
    }

    @Test
    @DisplayName("creates a category and refuses the same name again")
    void createsAndRefusesDuplicate() throws Exception {
        String body = """
                { "name": "Pets", "type": "EXPENSE", "budgetGroup": "NEEDS" }
                """;

        mockMvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.budgetGroup").value("NEEDS"));

        mockMvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("returns 400 for an expense category without a budget group")
    void expenseWithoutGroup() throws Exception {
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Misc", "type": "EXPENSE" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Categorias de despesa precisam de um grupo do orçamento (NEEDS ou WANTS)"));
    }
}

package com.portfolio.pocketwise.piggybank;

import com.portfolio.pocketwise.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PiggyBankIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("deposits move money from available to saved without changing the total")
    void depositMovesMoney() throws Exception {
        JsonNode before = balance();
        long id = createPiggyBank("Trip", "3000");

        move(id, "DEPOSIT", "250.00")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress.saved").value(250.00))
                .andExpect(jsonPath("$.progress.percentage").value(8));

        JsonNode after = balance();
        assertThat(after.get("available").decimalValue())
                .isEqualByComparingTo(before.get("available").decimalValue().subtract(new BigDecimal("250.00")));
        assertThat(after.get("saved").decimalValue())
                .isEqualByComparingTo(before.get("saved").decimalValue().add(new BigDecimal("250.00")));
        assertThat(after.get("total").decimalValue()).isEqualByComparingTo(before.get("total").decimalValue());

        mockMvc.perform(get("/api/piggy-banks/{id}/movements", id))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"));
    }

    @Test
    @DisplayName("refuses deposits above the available balance and withdrawals above the saved amount")
    void refusesImpossibleMovements() throws Exception {
        long id = createPiggyBank("Emergency fund", "10000");

        move(id, "DEPOSIT", "99999999.00")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Saldo disponível insuficiente para este depósito"));

        move(id, "DEPOSIT", "100.00").andExpect(status().isOk());
        move(id, "WITHDRAWAL", "150.00").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("only deletes a piggy bank after its money is withdrawn")
    void deleteNeedsEmptyPiggyBank() throws Exception {
        long id = createPiggyBank("New phone", "2000");
        move(id, "DEPOSIT", "80.00").andExpect(status().isOk());

        mockMvc.perform(delete("/api/piggy-banks/{id}", id)).andExpect(status().isConflict());

        move(id, "WITHDRAWAL", "80.00")
                .andExpect(jsonPath("$.progress.saved").value(0));
        mockMvc.perform(delete("/api/piggy-banks/{id}", id)).andExpect(status().isNoContent());
    }

    private long createPiggyBank(String name, String target) throws Exception {
        String json = mockMvc.perform(post("/api/piggy-banks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "%s", "targetAmount": %s }
                                """.formatted(name, target)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get("id").asLong();
    }

    private ResultActions move(long id, String type, String amount)
            throws Exception {
        return mockMvc.perform(post("/api/piggy-banks/{id}/movements", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "type": "%s", "amount": %s }
                        """.formatted(type, amount)));
    }

    private JsonNode balance() throws Exception {
        return objectMapper.readTree(mockMvc.perform(get("/api/balance"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }
}

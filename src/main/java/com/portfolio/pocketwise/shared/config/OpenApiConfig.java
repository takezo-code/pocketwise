package com.portfolio.pocketwise.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pocketwiseOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Pocketwise API")
                        .version("v1")
                        .description("Personal finance API focused on saving money: entries, fixed expenses, "
                                + "budget presets, piggy banks, dashboard and reports."));
    }
}

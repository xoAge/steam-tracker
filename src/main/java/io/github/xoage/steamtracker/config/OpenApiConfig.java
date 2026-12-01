package io.github.xoage.steamtracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Описание API для Swagger UI.*/
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI steamTrackerOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Steam Tracker API")
                .description("Отслеживание онлайна, цен и скидок Steam, всплески по z-score")
                .version("0.1.0"));
    }
}
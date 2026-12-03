package com.universidad.assistant.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionOpenApi {

    @Bean
    public OpenAPI documentacionAsistente() {
        return new OpenAPI().info(new Info()
                .title("ai-assistant-service")
                .version("1.0.0")
                .description("Asistente institucional basado en contexto y LLM por API"));
    }
}

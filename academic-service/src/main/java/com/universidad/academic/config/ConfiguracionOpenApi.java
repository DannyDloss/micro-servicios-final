package com.universidad.academic.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionOpenApi {

    @Bean
    public OpenAPI documentacionAcademica() {
        return new OpenAPI().info(new Info()
                .title("academic-service")
                .version("1.0.0")
                .description("Gestión académica con control por roles"));
    }
}

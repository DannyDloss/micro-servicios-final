package com.universidad.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionOpenApi {

    @Bean
    public OpenAPI documentacionAuth() {
        return new OpenAPI().info(new Info()
                .title("auth-service")
                .version("1.0.0")
                .description("Servicio de autenticación, roles y emisión de JWT"));
    }
}

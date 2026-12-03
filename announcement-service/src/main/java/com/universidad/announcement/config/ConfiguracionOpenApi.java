package com.universidad.announcement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionOpenApi {

    @Bean
    public OpenAPI documentacionAnuncios() {
        return new OpenAPI().info(new Info()
                .title("announcement-service")
                .version("1.0.0")
                .description("Anuncios institucionales con control por rol"));
    }
}

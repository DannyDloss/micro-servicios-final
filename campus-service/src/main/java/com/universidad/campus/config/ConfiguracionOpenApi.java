package com.universidad.campus.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionOpenApi {

    @Bean
    public OpenAPI documentacionCampus() {
        return new OpenAPI().info(new Info()
                .title("campus-service")
                .version("1.0.0")
                .description("Recintos, aulas y geolocalización con Haversine"));
    }
}

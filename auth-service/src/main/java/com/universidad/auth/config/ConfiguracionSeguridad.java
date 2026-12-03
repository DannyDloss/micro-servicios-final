package com.universidad.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class ConfiguracionSeguridad {

    @Bean
    public BCryptPasswordEncoder codificadorContrasenas() {
        return new BCryptPasswordEncoder();
    }
}

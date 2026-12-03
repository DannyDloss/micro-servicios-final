package com.universidad.assistant.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;

@Component
public class ClienteServicios {

    private final WebClient webClient;
    private final Map<String, String> urls;
    private final Duration timeout;

    public ClienteServicios(WebClient.Builder constructor,
                            @Value("${servicios.academic}") String academic,
                            @Value("${servicios.announcement}") String announcement,
                            @Value("${servicios.campus}") String campus,
                            @Value("${llm.timeout-segundos}") long timeoutSegundos) {
        this.webClient = constructor.build();
        this.urls = Map.of("academic", academic, "announcement", announcement, "campus", campus);
        this.timeout = Duration.ofSeconds(timeoutSegundos);
    }

    public Object listar(String servicio, String ruta, String autorizacion, String rol, Long estudianteId) {
        return webClient.get()
                .uri(urls.get(servicio) + ruta)
                .headers(cabeceras -> {
                    if (autorizacion != null && !autorizacion.isBlank()) {
                        cabeceras.set(HttpHeaders.AUTHORIZATION, autorizacion);
                    }
                    if (rol != null && !rol.isBlank()) {
                        cabeceras.set("X-Rol", rol);
                    }
                    if (estudianteId != null) {
                        cabeceras.set("X-Estudiante-Id", estudianteId.toString());
                    }
                })
                .retrieve()
                .bodyToMono(Object.class)
                .block(timeout);
    }
}

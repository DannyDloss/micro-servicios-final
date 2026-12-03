package com.universidad.assistant.llm;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class OpenAiLlmClient implements LlmClient {

    private final WebClient webClient;
    private final String modelo;
    private final String apiKey;
    private final Duration timeout;
    private final int maxTokens;

    public OpenAiLlmClient(WebClient.Builder constructor,
                           @Value("${llm.base-url}") String baseUrl,
                           @Value("${llm.model}") String modelo,
                           @Value("${llm.api-key}") String apiKey,
                           @Value("${llm.timeout-segundos}") long timeoutSegundos,
                           @Value("${llm.max-tokens}") int maxTokens) {
        this.webClient = constructor.baseUrl(baseUrl).build();
        this.modelo = modelo;
        this.apiKey = apiKey;
        this.timeout = Duration.ofSeconds(timeoutSegundos);
        this.maxTokens = maxTokens;
    }

    @Override
    public String completar(String instrucciones, String contenido) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new LlmException("El proveedor de IA no está configurado");
        }

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("model", modelo);
        cuerpo.put("messages", List.of(
                Map.of("role", "system", "content", instrucciones),
                Map.of("role", "user", "content", contenido)));
        cuerpo.put("max_tokens", maxTokens);
        cuerpo.put("temperature", 0.2);

        Map<String, Object> respuesta;
        try {
            respuesta = webClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(cuerpo)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, respuestaHttp -> respuestaHttp
                            .bodyToMono(String.class)
                            .defaultIfEmpty("")
                            .map(texto -> new LlmException("El proveedor de IA rechazó la solicitud")))
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block(timeout);
        } catch (LlmException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new LlmException("No fue posible contactar al proveedor de IA");
        }

        if (respuesta == null || !(respuesta.get("choices") instanceof List<?> opciones) || opciones.isEmpty()) {
            throw new LlmException("El proveedor de IA no devolvió opciones");
        }
        if (!(opciones.get(0) instanceof Map<?, ?> primera) || !(primera.get("message") instanceof Map<?, ?> mensaje)) {
            throw new LlmException("El proveedor de IA devolvió una respuesta inesperada");
        }
        Object texto = mensaje.get("content");
        if (texto == null || texto.toString().isBlank()) {
            throw new LlmException("El proveedor de IA devolvió una respuesta vacía");
        }
        return texto.toString().trim();
    }
}

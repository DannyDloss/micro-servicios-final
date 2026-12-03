package com.universidad.academic.client;

import com.universidad.academic.exception.PerfilEstudianteException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@Component
public class ClienteAuth {

    private final RestClient cliente;

    public ClienteAuth(RestClient.Builder constructor,
                       @Value("${auth.service.url:http://auth-service:8081}") String url) {
        this.cliente = constructor.baseUrl(url).build();
    }

    public void crearUsuario(String username, String password, Long estudianteId) {
        try {
            cliente.post()
                    .uri("/api/auth/usuarios")
                    .header("X-Rol", "ADMIN")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "username", username,
                            "password", password,
                            "estudianteId", estudianteId))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            HttpStatus estado = ex.getStatusCode().value() == 409
                    ? HttpStatus.CONFLICT
                    : HttpStatus.BAD_GATEWAY;
            throw new PerfilEstudianteException(
                    "No se pudo crear el acceso del estudiante. Verifique que el usuario no esté registrado.",
                    estado);
        } catch (RestClientException ex) {
            throw new PerfilEstudianteException(
                    "No se pudo contactar al servicio de autenticación.",
                    HttpStatus.BAD_GATEWAY);
        }
    }
}

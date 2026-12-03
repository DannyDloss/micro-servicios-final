package com.universidad.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class FiltroJwt implements GlobalFilter, Ordered {

    private static final List<String> RUTAS_PUBLICAS = List.of("/api/auth/login");

    private final SecretKey claveJwt;

    public FiltroJwt(SecretKey claveJwt) {
        this.claveJwt = claveJwt;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String ruta = exchange.getRequest().getPath().value();
        if (esPublica(ruta)) {
            return chain.filter(exchange);
        }

        String autorizacion = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (autorizacion == null || !autorizacion.startsWith("Bearer ")) {
            return sinAutorizacion(exchange, "Falta el token JWT");
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(claveJwt)
                    .build()
                    .parseSignedClaims(autorizacion.substring(7))
                    .getPayload();

            ServerHttpRequest.Builder constructor = exchange.getRequest().mutate();

            Object usuarioId = claims.get("usuarioId");
            if (usuarioId != null) {
                constructor.header("X-Usuario-Id", usuarioId.toString());
            }

            Object rol = claims.get("rol");
            if (rol != null) {
                constructor.header("X-Rol", rol.toString());
            }
            Object estudianteId = claims.get("estudianteId");
            if (estudianteId != null) {
                constructor.header("X-Estudiante-Id", estudianteId.toString());
            }

            ServerHttpRequest solicitud = constructor.build();
            return chain.filter(exchange.mutate().request(solicitud).build());
        } catch (JwtException | IllegalArgumentException ex) {
            return sinAutorizacion(exchange, "Token JWT inválido o expirado");
        }
    }

    private boolean esPublica(String ruta) {
        return RUTAS_PUBLICAS.contains(ruta)
                || ruta.startsWith("/api/auth/swagger-ui")
                || ruta.startsWith("/api/auth/v3/api-docs")
                || ruta.startsWith("/api/academic/swagger-ui")
                || ruta.startsWith("/api/academic/v3/api-docs")
                || ruta.startsWith("/api/campus/swagger-ui")
                || ruta.startsWith("/api/campus/v3/api-docs")
                || ruta.startsWith("/api/announcements/swagger-ui")
                || ruta.startsWith("/api/announcements/v3/api-docs")
                || ruta.startsWith("/api/assistant/swagger-ui")
                || ruta.startsWith("/api/assistant/v3/api-docs")
                || ruta.equals("/")
                || ruta.equals("/index.html")
                || ruta.equals("/app.js")
                || ruta.equals("/styles.css")
                || ruta.equals("/favicon.ico");
    }

    private Mono<Void> sinAutorizacion(ServerWebExchange exchange, String detalle) {
        var respuesta = exchange.getResponse();
        respuesta.setStatusCode(HttpStatus.UNAUTHORIZED);
        respuesta.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String cuerpo = "{\"error\":\"No autorizado\",\"detalle\":\"" + detalle + "\"}";
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        return respuesta.writeWith(Mono.just(new DefaultDataBufferFactory().wrap(bytes)));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}

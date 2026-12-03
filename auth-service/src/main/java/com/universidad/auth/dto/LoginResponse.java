package com.universidad.auth.dto;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String rol,
        Long estudianteId,
        String username) {
}

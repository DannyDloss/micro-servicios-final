package com.universidad.auth.dto;

public record UsuarioCreadoResponse(
        Long id,
        String username,
        String rol,
        Long estudianteId) {
}

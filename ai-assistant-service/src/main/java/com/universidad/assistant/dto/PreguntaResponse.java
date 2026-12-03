package com.universidad.assistant.dto;

public record PreguntaResponse(
        String respuesta,
        String intencion,
        String fuente,
        Long historialId) {
}

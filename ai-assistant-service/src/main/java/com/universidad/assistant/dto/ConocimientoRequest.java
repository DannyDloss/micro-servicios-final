package com.universidad.assistant.dto;

import jakarta.validation.constraints.NotBlank;

public record ConocimientoRequest(
        @NotBlank(message = "La categoría es obligatoria")
        String categoria,

        @NotBlank(message = "La pregunta es obligatoria")
        String pregunta,

        @NotBlank(message = "La respuesta es obligatoria")
        String respuesta,

        @NotBlank(message = "Las palabras clave son obligatorias")
        String palabrasClave,

        Boolean activa) {
}

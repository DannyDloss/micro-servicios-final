package com.universidad.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PreguntaRequest(
        @NotBlank(message = "La pregunta es obligatoria")
        @Size(max = 500, message = "La pregunta no puede superar 500 caracteres")
        String pregunta) {
}

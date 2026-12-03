package com.universidad.announcement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AnuncioRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede superar 150 caracteres")
        String titulo,

        @NotBlank(message = "El contenido es obligatorio")
        String contenido,

        LocalDateTime fechaPublicacion,

        @Positive(message = "El recinto debe ser positivo")
        Long recintoId,

        Boolean vigente) {
}

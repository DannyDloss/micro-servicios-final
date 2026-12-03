package com.universidad.academic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record InscripcionRequest(
        @NotNull(message = "El identificador del estudiante es obligatorio")
        @Positive(message = "El identificador del estudiante debe ser positivo")
        Long estudianteId,

        @NotNull(message = "El identificador de la materia es obligatorio")
        @Positive(message = "El identificador de la materia debe ser positivo")
        Long materiaId,

        @NotBlank(message = "El periodo es obligatorio")
        @Size(max = 20, message = "El periodo no puede superar 20 caracteres")
        String periodo,

        @NotNull(message = "La fecha de inscripción es obligatoria")
        LocalDate fechaInscripcion,

        @Pattern(regexp = "ACTIVA|RETIRADA|COMPLETADA", message = "El estado no es válido")
        String estado) {
}

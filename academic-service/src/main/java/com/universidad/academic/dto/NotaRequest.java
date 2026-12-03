package com.universidad.academic.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NotaRequest(
        @NotNull(message = "El identificador de la inscripción es obligatorio")
        @Positive(message = "El identificador de la inscripción debe ser positivo")
        Long inscripcionId,

        @NotBlank(message = "El tipo es obligatorio")
        @Pattern(regexp = "PARCIAL|TAREA|EXAMEN|FINAL", message = "El tipo debe ser PARCIAL, TAREA, EXAMEN o FINAL")
        String tipo,

        @NotNull(message = "El valor es obligatorio")
        @DecimalMin(value = "0", message = "El valor no puede ser negativo")
        @DecimalMax(value = "100", message = "El valor no puede superar 100")
        BigDecimal valor,

        @NotNull(message = "La fecha de registro es obligatoria")
        LocalDate fechaRegistro) {
}

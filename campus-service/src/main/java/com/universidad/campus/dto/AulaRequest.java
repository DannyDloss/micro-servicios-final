package com.universidad.campus.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record AulaRequest(
        @NotNull(message = "El recinto es obligatorio")
        @Positive(message = "El recinto debe ser positivo")
        Long recintoId,

        @NotBlank(message = "El código es obligatorio")
        String codigo,

        @NotBlank(message = "El edificio es obligatorio")
        String edificio,

        @NotNull(message = "El piso es obligatorio")
        @Min(value = 0, message = "El piso no puede ser negativo")
        @Max(value = 20, message = "El piso no puede superar 20")
        Integer piso,

        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad debe ser al menos 1")
        Integer capacidad,

        @NotNull(message = "La latitud es obligatoria")
        @DecimalMin(value = "-90", message = "La latitud no es válida")
        @DecimalMax(value = "90", message = "La latitud no es válida")
        BigDecimal latitud,

        @NotNull(message = "La longitud es obligatoria")
        @DecimalMin(value = "-180", message = "La longitud no es válida")
        @DecimalMax(value = "180", message = "La longitud no es válida")
        BigDecimal longitud,

        Boolean activa) {
}

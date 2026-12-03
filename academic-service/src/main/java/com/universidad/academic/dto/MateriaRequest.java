package com.universidad.academic.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record MateriaRequest(
        @NotBlank(message = "El código es obligatorio")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @Min(value = 1, message = "Los créditos deben ser al menos 1")
        @Max(value = 12, message = "Los créditos no pueden superar 12")
        Integer creditos,

        Boolean activa) {
}

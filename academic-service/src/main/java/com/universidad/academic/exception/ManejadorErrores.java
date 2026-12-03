package com.universidad.academic.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<Map<String, Object>> accesoDenegado(AccesoDenegadoException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(cuerpo("Acceso denegado", ex.getMessage()));
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> noEncontrado(RecursoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(cuerpo("Recurso no encontrado", ex.getMessage()));
    }

    @ExceptionHandler(PerfilEstudianteException.class)
    public ResponseEntity<Map<String, Object>> perfilEstudiante(PerfilEstudianteException ex) {
        return ResponseEntity.status(ex.getEstado())
                .body(cuerpo("No se pudo crear el perfil", ex.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class, ConstraintViolationException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, Object>> validacion(Exception ex) {
        String detalle;
        if (ex instanceof MethodArgumentNotValidException validacion) {
            detalle = validacion.getBindingResult().getFieldErrors().isEmpty()
                    ? "La petición contiene datos inválidos"
                    : validacion.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        } else {
            detalle = ex.getMessage() == null ? "La petición contiene datos inválidos" : ex.getMessage();
        }
        return ResponseEntity.badRequest().body(cuerpo("Validación fallida", detalle));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> conflicto(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(cuerpo("Conflicto de datos", "El registro ya existe o vulnera una restricción"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> general(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(cuerpo("Error interno", "No fue posible procesar la solicitud"));
    }

    private Map<String, Object> cuerpo(String error, String detalle) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("error", error);
        respuesta.put("detalle", detalle);
        respuesta.put("timestamp", Instant.now().toString());
        return respuesta;
    }
}

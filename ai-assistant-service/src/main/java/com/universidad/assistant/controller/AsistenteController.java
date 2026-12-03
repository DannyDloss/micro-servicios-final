package com.universidad.assistant.controller;

import com.universidad.assistant.dto.ConocimientoRequest;
import com.universidad.assistant.dto.PreguntaRequest;
import com.universidad.assistant.dto.PreguntaResponse;
import com.universidad.assistant.service.AsistenteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
@Tag(name = "Asistente IA", description = "Preguntas institucionales y base de conocimiento")
public class AsistenteController {

    private final AsistenteService servicio;

    public AsistenteController(AsistenteService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/preguntar")
    @Operation(summary = "Preguntar al asistente", description = "Responde usando contexto institucional real")
    public PreguntaResponse preguntar(
            @Valid @RequestBody PreguntaRequest dto,
            @RequestHeader(value = "Authorization", required = false) String autorizacion,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @RequestHeader(value = "X-Estudiante-Id", required = false) Long estudianteId) {
        return servicio.preguntar(dto, autorizacion, rol, estudianteId);
    }

    @GetMapping("/conocimiento")
    public Map<String, Object> listarConocimiento() {
        return envolver(servicio.listarConocimiento());
    }

    @PostMapping("/conocimiento")
    public ResponseEntity<Map<String, Object>> crearConocimiento(
            @Valid @RequestBody ConocimientoRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearConocimiento(dto, rol));
    }

    @PutMapping("/conocimiento/{id}")
    public Map<String, Object> actualizarConocimiento(
            @PathVariable Long id,
            @Valid @RequestBody ConocimientoRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.actualizarConocimiento(id, dto, rol);
    }

    @DeleteMapping("/conocimiento/{id}")
    public Map<String, Object> eliminarConocimiento(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.eliminarConocimiento(id, rol);
    }

    @GetMapping("/historial/mio")
    public Map<String, Object> listarHistorialMio(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @RequestHeader(value = "X-Estudiante-Id", required = false) Long estudianteId) {
        return envolver(servicio.listarHistorial(rol, estudianteId));
    }

    @GetMapping("/historial")
    public Map<String, Object> listarHistorial(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @RequestHeader(value = "X-Estudiante-Id", required = false) Long estudianteId) {
        return envolver(servicio.listarHistorial(rol, estudianteId));
    }

    private Map<String, Object> envolver(List<Map<String, Object>> filas) {
        return Map.of("datos", filas);
    }
}

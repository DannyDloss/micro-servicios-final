package com.universidad.academic.controller;

import com.universidad.academic.dto.EstudianteRequest;
import com.universidad.academic.dto.InscripcionRequest;
import com.universidad.academic.dto.MateriaRequest;
import com.universidad.academic.dto.NotaRequest;
import com.universidad.academic.dto.PerfilEstudianteRequest;
import com.universidad.academic.service.AcademicoService;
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

import java.util.Map;

@RestController
@RequestMapping("/api/academic")
@Tag(name = "Académico", description = "Estudiantes, materias, inscripciones y notas")
public class AcademicoController {

    private final AcademicoService servicio;

    public AcademicoController(AcademicoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/estudiantes")
    @Operation(summary = "Listar estudiantes", description = "Solo ADMIN")
    public Map<String, Object> listarEstudiantes(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return envolver(servicio.listarEstudiantes(rol));
    }

    @GetMapping("/estudiantes/{id}")
    public Map<String, Object> obtenerEstudiante(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @RequestHeader(value = "X-Estudiante-Id", required = false) Long estudianteId) {
        return servicio.obtenerEstudiante(id, rol, estudianteId);
    }

    @PostMapping("/estudiantes")
    public ResponseEntity<Map<String, Object>> crearEstudiante(
            @Valid @RequestBody EstudianteRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearEstudiante(dto, rol));
    }

    @PostMapping("/estudiantes/perfil")
    @Operation(summary = "Crear perfil de estudiante", description = "Solo ADMIN; crea la ficha académica y su acceso al portal")
    public ResponseEntity<Map<String, Object>> crearPerfilEstudiante(
            @Valid @RequestBody PerfilEstudianteRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearPerfilEstudiante(dto, rol));
    }

    @PutMapping("/estudiantes/{id}")
    public Map<String, Object> actualizarEstudiante(
            @PathVariable Long id,
            @Valid @RequestBody EstudianteRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.actualizarEstudiante(id, dto, rol);
    }

    @DeleteMapping("/estudiantes/{id}")
    public Map<String, Object> eliminarEstudiante(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.eliminarEstudiante(id, rol);
    }

    @GetMapping("/materias")
    public Map<String, Object> listarMaterias() {
        return envolver(servicio.listarMaterias());
    }

    @GetMapping("/materias/{id}")
    public Map<String, Object> obtenerMateria(@PathVariable Long id) {
        return servicio.obtenerMateria(id);
    }

    @PostMapping("/materias")
    public ResponseEntity<Map<String, Object>> crearMateria(
            @Valid @RequestBody MateriaRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearMateria(dto, rol));
    }

    @PutMapping("/materias/{id}")
    public Map<String, Object> actualizarMateria(
            @PathVariable Long id,
            @Valid @RequestBody MateriaRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.actualizarMateria(id, dto, rol);
    }

    @DeleteMapping("/materias/{id}")
    public Map<String, Object> eliminarMateria(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.eliminarMateria(id, rol);
    }

    @GetMapping("/inscripciones")
    public Map<String, Object> listarInscripciones(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return envolver(servicio.listarInscripciones(rol));
    }

    @GetMapping("/inscripciones/mias")
    public Map<String, Object> listarMisInscripciones(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @RequestHeader(value = "X-Estudiante-Id", required = false) Long estudianteId) {
        return envolver(servicio.listarMisInscripciones(rol, estudianteId));
    }

    @GetMapping("/inscripciones/{id}")
    public Map<String, Object> obtenerInscripcion(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @RequestHeader(value = "X-Estudiante-Id", required = false) Long estudianteId) {
        return servicio.obtenerInscripcion(id, rol, estudianteId);
    }

    @PostMapping("/inscripciones")
    public ResponseEntity<Map<String, Object>> crearInscripcion(
            @Valid @RequestBody InscripcionRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearInscripcion(dto, rol));
    }

    @PutMapping("/inscripciones/{id}")
    public Map<String, Object> actualizarInscripcion(
            @PathVariable Long id,
            @Valid @RequestBody InscripcionRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.actualizarInscripcion(id, dto, rol);
    }

    @DeleteMapping("/inscripciones/{id}")
    public Map<String, Object> eliminarInscripcion(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.eliminarInscripcion(id, rol);
    }

    @PutMapping("/inscripciones/{id}/retirar")
    @Operation(summary = "Retirar materia", description = "Solo ADMIN; cambia el estado de la inscripción a RETIRADA")
    public Map<String, Object> retirarInscripcion(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.retirarInscripcion(id, rol);
    }

    @GetMapping("/notas")
    public Map<String, Object> listarNotas(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return envolver(servicio.listarNotas(rol));
    }

    @GetMapping("/notas/mias")
    public Map<String, Object> listarMisNotas(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @RequestHeader(value = "X-Estudiante-Id", required = false) Long estudianteId) {
        return envolver(servicio.listarMisNotas(rol, estudianteId));
    }

    @GetMapping("/notas/{id}")
    public Map<String, Object> obtenerNota(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @RequestHeader(value = "X-Estudiante-Id", required = false) Long estudianteId) {
        return servicio.obtenerNota(id, rol, estudianteId);
    }

    @PostMapping("/notas")
    public ResponseEntity<Map<String, Object>> crearNota(
            @Valid @RequestBody NotaRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearNota(dto, rol));
    }

    @PutMapping("/notas/{id}")
    public Map<String, Object> actualizarNota(
            @PathVariable Long id,
            @Valid @RequestBody NotaRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.actualizarNota(id, dto, rol);
    }

    @DeleteMapping("/notas/{id}")
    public Map<String, Object> eliminarNota(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.eliminarNota(id, rol);
    }

    private Map<String, Object> envolver(java.util.List<Map<String, Object>> filas) {
        return Map.of("datos", filas);
    }
}

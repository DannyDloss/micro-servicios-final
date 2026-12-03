package com.universidad.announcement.controller;

import com.universidad.announcement.dto.AnuncioRequest;
import com.universidad.announcement.service.AnuncioService;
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
@RequestMapping("/api/announcements")
@Tag(name = "Anuncios", description = "Anuncios vigentes y administración")
public class AnuncioController {

    private final AnuncioService servicio;

    public AnuncioController(AnuncioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar anuncios vigentes", description = "Disponible para cualquier usuario autenticado")
    public Map<String, Object> listarVigentes() {
        return envolver(servicio.listarVigentes());
    }

    @GetMapping("/todos")
    public Map<String, Object> listarTodos(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return envolver(servicio.listarTodos(rol));
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(
            @Valid @RequestBody AnuncioRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @RequestHeader(value = "X-Usuario-Id", required = false) Long usuarioId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(dto, rol, usuarioId));
    }

    @PutMapping("/{id}")
    public Map<String, Object> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody AnuncioRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.actualizar(id, dto, rol);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> eliminar(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.eliminar(id, rol);
    }

    private Map<String, Object> envolver(List<Map<String, Object>> filas) {
        return Map.of("datos", filas);
    }
}

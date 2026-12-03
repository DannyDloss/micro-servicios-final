package com.universidad.campus.controller;

import com.universidad.campus.dto.AulaRequest;
import com.universidad.campus.dto.RecintoRequest;
import com.universidad.campus.service.CampusService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/campus")
@Tag(name = "Campus", description = "Recintos, aulas y geolocalización")
public class CampusController {

    private final CampusService servicio;

    public CampusController(CampusService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/recintos")
    public Map<String, Object> listarRecintos() {
        return envolver(servicio.listarRecintos());
    }

    @GetMapping("/recintos/cercano")
    @Operation(summary = "Recinto más cercano", description = "Usa Haversine sobre las coordenadas dadas")
    public Map<String, Object> recintoCercano(
            @RequestParam BigDecimal lat, @RequestParam BigDecimal lng) {
        return servicio.recintoCercano(lat, lng);
    }

    @GetMapping("/recintos/{id}")
    public Map<String, Object> obtenerRecinto(@PathVariable Long id) {
        return servicio.obtenerRecinto(id);
    }

    @GetMapping("/recintos/{id}/aulas")
    public Map<String, Object> listarAulasPorRecinto(@PathVariable Long id) {
        return envolver(servicio.listarAulasPorRecinto(id));
    }

    @PostMapping("/recintos")
    public ResponseEntity<Map<String, Object>> crearRecinto(
            @Valid @RequestBody RecintoRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearRecinto(dto, rol));
    }

    @PutMapping("/recintos/{id}")
    public Map<String, Object> actualizarRecinto(
            @PathVariable Long id,
            @Valid @RequestBody RecintoRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.actualizarRecinto(id, dto, rol);
    }

    @DeleteMapping("/recintos/{id}")
    public Map<String, Object> eliminarRecinto(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.eliminarRecinto(id, rol);
    }

    @GetMapping("/aulas")
    public Map<String, Object> listarAulas() {
        return envolver(servicio.listarAulas());
    }

    @GetMapping("/aulas/{id}")
    public Map<String, Object> obtenerAula(@PathVariable Long id) {
        return servicio.obtenerAula(id);
    }

    @GetMapping("/aulas/{id}/ubicacion")
    public Map<String, Object> ubicacionAula(@PathVariable Long id) {
        return servicio.ubicacionAula(id);
    }

    @PostMapping("/aulas")
    public ResponseEntity<Map<String, Object>> crearAula(
            @Valid @RequestBody AulaRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearAula(dto, rol));
    }

    @PutMapping("/aulas/{id}")
    public Map<String, Object> actualizarAula(
            @PathVariable Long id,
            @Valid @RequestBody AulaRequest dto,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.actualizarAula(id, dto, rol);
    }

    @DeleteMapping("/aulas/{id}")
    public Map<String, Object> eliminarAula(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return servicio.eliminarAula(id, rol);
    }

    private Map<String, Object> envolver(List<Map<String, Object>> filas) {
        return Map.of("datos", filas);
    }
}

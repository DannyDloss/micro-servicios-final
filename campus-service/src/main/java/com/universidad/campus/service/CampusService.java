package com.universidad.campus.service;

import com.universidad.campus.dto.AulaRequest;
import com.universidad.campus.dto.RecintoRequest;
import com.universidad.campus.exception.AccesoDenegadoException;
import com.universidad.campus.exception.RecursoNoEncontradoException;
import com.universidad.campus.repository.AulaRepository;
import com.universidad.campus.repository.RecintoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class CampusService {

    private static final String ADMIN = "ADMIN";

    private final RecintoRepository recintoRepository;
    private final AulaRepository aulaRepository;

    public CampusService(RecintoRepository recintoRepository, AulaRepository aulaRepository) {
        this.recintoRepository = recintoRepository;
        this.aulaRepository = aulaRepository;
    }

    public List<Map<String, Object>> listarRecintos() {
        return recintoRepository.listar();
    }

    public Map<String, Object> obtenerRecinto(Long id) {
        return recintoRepository.obtener(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el recinto"));
    }

    public Map<String, Object> crearRecinto(RecintoRequest dto, String rol) {
        requiereAdmin(rol);
        Long id = recintoRepository.crear(dto.nombre(), dto.ciudad(), dto.latitud(), dto.longitud());
        return Map.of("id", id);
    }

    public Map<String, Object> actualizarRecinto(Long id, RecintoRequest dto, String rol) {
        requiereAdmin(rol);
        boolean activo = dto.activo() == null || dto.activo();
        return verificarFilas(recintoRepository.actualizar(
                id, dto.nombre(), dto.ciudad(), dto.latitud(), dto.longitud(), activo),
                "No se encontró el recinto");
    }

    public Map<String, Object> eliminarRecinto(Long id, String rol) {
        requiereAdmin(rol);
        return verificarFilas(recintoRepository.eliminar(id), "No se encontró el recinto");
    }

    public Map<String, Object> recintoCercano(BigDecimal latitud, BigDecimal longitud) {
        validarCoordenada(latitud, longitud);
        return recintoRepository.cercano(latitud, longitud)
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay recintos activos"));
    }

    public List<Map<String, Object>> listarAulas() {
        return aulaRepository.listar();
    }

    public List<Map<String, Object>> listarAulasPorRecinto(Long recintoId) {
        obtenerRecinto(recintoId);
        return aulaRepository.listarPorRecinto(recintoId);
    }

    public Map<String, Object> obtenerAula(Long id) {
        return aulaRepository.obtener(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el aula"));
    }

    public Map<String, Object> ubicacionAula(Long id) {
        return aulaRepository.obtenerUbicacion(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el aula"));
    }

    public Map<String, Object> crearAula(AulaRequest dto, String rol) {
        requiereAdmin(rol);
        obtenerRecinto(dto.recintoId());
        Long id = aulaRepository.crear(dto.recintoId(), dto.codigo(), dto.edificio(), dto.piso(),
                dto.capacidad(), dto.latitud(), dto.longitud());
        return Map.of("id", id);
    }

    public Map<String, Object> actualizarAula(Long id, AulaRequest dto, String rol) {
        requiereAdmin(rol);
        boolean activa = dto.activa() == null || dto.activa();
        return verificarFilas(aulaRepository.actualizar(id, dto.recintoId(), dto.codigo(), dto.edificio(),
                dto.piso(), dto.capacidad(), dto.latitud(), dto.longitud(), activa),
                "No se encontró el aula");
    }

    public Map<String, Object> eliminarAula(Long id, String rol) {
        requiereAdmin(rol);
        return verificarFilas(aulaRepository.eliminar(id), "No se encontró el aula");
    }

    private void requiereAdmin(String rol) {
        if (!ADMIN.equalsIgnoreCase(rol == null ? "" : rol)) {
            throw new AccesoDenegadoException("Se requiere el rol ADMIN");
        }
    }

    private void validarCoordenada(BigDecimal latitud, BigDecimal longitud) {
        if (latitud == null || longitud == null
                || latitud.compareTo(BigDecimal.valueOf(-90)) < 0
                || latitud.compareTo(BigDecimal.valueOf(90)) > 0
                || longitud.compareTo(BigDecimal.valueOf(-180)) < 0
                || longitud.compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException("Las coordenadas no son válidas");
        }
    }

    private Map<String, Object> verificarFilas(int filas, String mensaje) {
        if (filas == 0) {
            throw new RecursoNoEncontradoException(mensaje);
        }
        return Map.of("filas", filas);
    }
}

package com.universidad.announcement.service;

import com.universidad.announcement.dto.AnuncioRequest;
import com.universidad.announcement.exception.AccesoDenegadoException;
import com.universidad.announcement.exception.RecursoNoEncontradoException;
import com.universidad.announcement.repository.AnuncioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AnuncioService {

    private static final String ADMIN = "ADMIN";

    private final AnuncioRepository anuncioRepository;

    public AnuncioService(AnuncioRepository anuncioRepository) {
        this.anuncioRepository = anuncioRepository;
    }

    public List<Map<String, Object>> listarVigentes() {
        return anuncioRepository.listarVigentes();
    }

    public List<Map<String, Object>> listarTodos(String rol) {
        requiereAdmin(rol);
        return anuncioRepository.listar();
    }

    public Map<String, Object> obtener(Long id) {
        return anuncioRepository.obtener(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el anuncio"));
    }

    public Map<String, Object> crear(AnuncioRequest dto, String rol, Long creadoPor) {
        requiereAdmin(rol);
        LocalDateTime fecha = dto.fechaPublicacion() == null ? LocalDateTime.now() : dto.fechaPublicacion();
        boolean vigente = dto.vigente() == null || dto.vigente();
        Long id = anuncioRepository.crear(
                dto.titulo(), dto.contenido(), fecha, dto.recintoId(), vigente, creadoPor);
        return Map.of("id", id);
    }

    public Map<String, Object> actualizar(Long id, AnuncioRequest dto, String rol) {
        requiereAdmin(rol);
        LocalDateTime fecha = dto.fechaPublicacion() == null ? LocalDateTime.now() : dto.fechaPublicacion();
        boolean vigente = dto.vigente() == null || dto.vigente();
        int filas = anuncioRepository.actualizar(
                id, dto.titulo(), dto.contenido(), fecha, dto.recintoId(), vigente);
        if (filas == 0) {
            throw new RecursoNoEncontradoException("No se encontró el anuncio");
        }
        return Map.of("filas", filas);
    }

    public Map<String, Object> eliminar(Long id, String rol) {
        requiereAdmin(rol);
        int filas = anuncioRepository.eliminar(id);
        if (filas == 0) {
            throw new RecursoNoEncontradoException("No se encontró el anuncio");
        }
        return Map.of("filas", filas);
    }

    private void requiereAdmin(String rol) {
        if (!ADMIN.equalsIgnoreCase(rol == null ? "" : rol)) {
            throw new AccesoDenegadoException("Se requiere el rol ADMIN");
        }
    }
}

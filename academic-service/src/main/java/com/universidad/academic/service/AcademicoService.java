package com.universidad.academic.service;

import com.universidad.academic.client.ClienteAuth;
import com.universidad.academic.dto.EstudianteRequest;
import com.universidad.academic.dto.InscripcionRequest;
import com.universidad.academic.dto.MateriaRequest;
import com.universidad.academic.dto.NotaRequest;
import com.universidad.academic.dto.PerfilEstudianteRequest;
import com.universidad.academic.exception.AccesoDenegadoException;
import com.universidad.academic.exception.RecursoNoEncontradoException;
import com.universidad.academic.repository.EstudianteRepository;
import com.universidad.academic.repository.InscripcionRepository;
import com.universidad.academic.repository.MateriaRepository;
import com.universidad.academic.repository.NotaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AcademicoService {

    private static final String ADMIN = "ADMIN";
    private static final String ESTUDIANTE = "ESTUDIANTE";

    private final EstudianteRepository estudianteRepository;
    private final MateriaRepository materiaRepository;
    private final InscripcionRepository inscripcionRepository;
    private final NotaRepository notaRepository;
    private final ClienteAuth clienteAuth;

    public AcademicoService(EstudianteRepository estudianteRepository,
                            MateriaRepository materiaRepository,
                            InscripcionRepository inscripcionRepository,
                            NotaRepository notaRepository,
                            ClienteAuth clienteAuth) {
        this.estudianteRepository = estudianteRepository;
        this.materiaRepository = materiaRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.notaRepository = notaRepository;
        this.clienteAuth = clienteAuth;
    }

    public List<Map<String, Object>> listarEstudiantes(String rol) {
        requiereAdmin(rol);
        return estudianteRepository.listar();
    }

    public Map<String, Object> obtenerEstudiante(Long id, String rol, Long estudianteId) {
        Map<String, Object> estudiante = estudianteRepository.obtener(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el estudiante"));
        verificarPropietario(id, rol, estudianteId);
        return estudiante;
    }

    public Map<String, Object> crearEstudiante(EstudianteRequest dto, String rol) {
        requiereAdmin(rol);
        Long id = estudianteRepository.crear(dto.matricula(), dto.nombre(), dto.apellido(), dto.correo());
        return Map.of("id", id);
    }

    public Map<String, Object> crearPerfilEstudiante(PerfilEstudianteRequest dto, String rol) {
        requiereAdmin(rol);
        Long id = estudianteRepository.crear(dto.matricula(), dto.nombre(), dto.apellido(), dto.correo());
        try {
            clienteAuth.crearUsuario(dto.username().trim(), dto.password(), id);
        } catch (RuntimeException ex) {
            try {
                estudianteRepository.eliminar(id);
            } catch (RuntimeException ignored) {
            }
            throw ex;
        }
        return Map.of("id", id, "username", dto.username().trim());
    }

    public Map<String, Object> actualizarEstudiante(Long id, EstudianteRequest dto, String rol) {
        requiereAdmin(rol);
        boolean activo = dto.activo() == null || dto.activo();
        int filas = estudianteRepository.actualizar(
                id, dto.matricula(), dto.nombre(), dto.apellido(), dto.correo(), activo);
        return verificarFilas(filas, "No se encontró el estudiante");
    }

    public Map<String, Object> eliminarEstudiante(Long id, String rol) {
        requiereAdmin(rol);
        return verificarFilas(estudianteRepository.eliminar(id), "No se encontró el estudiante");
    }

    public List<Map<String, Object>> listarMaterias() {
        return materiaRepository.listar();
    }

    public Map<String, Object> obtenerMateria(Long id) {
        return materiaRepository.obtener(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la materia"));
    }

    public Map<String, Object> crearMateria(MateriaRequest dto, String rol) {
        requiereAdmin(rol);
        Long id = materiaRepository.crear(dto.codigo(), dto.nombre(), dto.creditos());
        return Map.of("id", id);
    }

    public Map<String, Object> actualizarMateria(Long id, MateriaRequest dto, String rol) {
        requiereAdmin(rol);
        boolean activa = dto.activa() == null || dto.activa();
        int filas = materiaRepository.actualizar(id, dto.codigo(), dto.nombre(), dto.creditos(), activa);
        return verificarFilas(filas, "No se encontró la materia");
    }

    public Map<String, Object> eliminarMateria(Long id, String rol) {
        requiereAdmin(rol);
        return verificarFilas(materiaRepository.eliminar(id), "No se encontró la materia");
    }

    public List<Map<String, Object>> listarInscripciones(String rol) {
        requiereAdmin(rol);
        return inscripcionRepository.listar();
    }

    public List<Map<String, Object>> listarMisInscripciones(String rol, Long estudianteId) {
        requiereEstudiante(rol, estudianteId);
        return inscripcionRepository.listarPorEstudiante(estudianteId);
    }

    public Map<String, Object> obtenerInscripcion(Long id, String rol, Long estudianteId) {
        Map<String, Object> inscripcion = inscripcionRepository.obtener(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la inscripción"));
        Object propietario = inscripcion.get("estudiante_id");
        Long propietarioId = propietario instanceof Number numero ? numero.longValue() : null;
        verificarPropietario(propietarioId, rol, estudianteId);
        return inscripcion;
    }

    public Map<String, Object> crearInscripcion(InscripcionRequest dto, String rol) {
        requiereAdmin(rol);
        Long id = inscripcionRepository.crear(
                dto.estudianteId(), dto.materiaId(), dto.periodo(), dto.fechaInscripcion());
        return Map.of("id", id);
    }

    public Map<String, Object> actualizarInscripcion(Long id, InscripcionRequest dto, String rol) {
        requiereAdmin(rol);
        if (dto.estado() == null || dto.estado().isBlank()) {
            throw new IllegalArgumentException("El estado es obligatorio para actualizar la inscripción");
        }
        int filas = inscripcionRepository.actualizar(id, dto.periodo(), dto.estado());
        return verificarFilas(filas, "No se encontró la inscripción");
    }

    public Map<String, Object> eliminarInscripcion(Long id, String rol) {
        requiereAdmin(rol);
        return verificarFilas(inscripcionRepository.eliminar(id), "No se encontró la inscripción");
    }

    public Map<String, Object> retirarInscripcion(Long id, String rol) {
        requiereAdmin(rol);
        return verificarFilas(inscripcionRepository.retirar(id), "No se encontró la inscripción");
    }

    public List<Map<String, Object>> listarNotas(String rol) {
        requiereAdmin(rol);
        return notaRepository.listar();
    }

    public List<Map<String, Object>> listarMisNotas(String rol, Long estudianteId) {
        requiereEstudiante(rol, estudianteId);
        return notaRepository.listarPorEstudiante(estudianteId);
    }

    public Map<String, Object> obtenerNota(Long id, String rol, Long estudianteId) {
        if (ADMIN.equalsIgnoreCase(rol == null ? "" : rol)) {
            return notaRepository.obtener(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la nota"));
        }
        requiereEstudiante(rol, estudianteId);
        return notaRepository.listarPorEstudiante(estudianteId).stream()
                .filter(nota -> id.equals(valorLong(nota.get("id"))))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la nota"));
    }

    public Map<String, Object> crearNota(NotaRequest dto, String rol) {
        requiereAdmin(rol);
        Long id = notaRepository.crear(
                dto.inscripcionId(), dto.tipo(), dto.valor(), dto.fechaRegistro());
        return Map.of("id", id);
    }

    public Map<String, Object> actualizarNota(Long id, NotaRequest dto, String rol) {
        requiereAdmin(rol);
        int filas = notaRepository.actualizar(id, dto.tipo(), dto.valor(), dto.fechaRegistro());
        return verificarFilas(filas, "No se encontró la nota");
    }

    public Map<String, Object> eliminarNota(Long id, String rol) {
        requiereAdmin(rol);
        return verificarFilas(notaRepository.eliminar(id), "No se encontró la nota");
    }

    private void requiereAdmin(String rol) {
        if (!ADMIN.equalsIgnoreCase(rol == null ? "" : rol)) {
            throw new AccesoDenegadoException("Se requiere el rol ADMIN");
        }
    }

    private void requiereEstudiante(String rol, Long estudianteId) {
        if (estudianteId == null) {
            throw new AccesoDenegadoException("No se identificó al estudiante autenticado");
        }
        String rolNormalizado = rol == null ? "" : rol;
        if (!ADMIN.equalsIgnoreCase(rolNormalizado) && !ESTUDIANTE.equalsIgnoreCase(rolNormalizado)) {
            throw new AccesoDenegadoException("Rol no autorizado para consultar datos académicos");
        }
    }

    private void verificarPropietario(Long propietarioId, String rol, Long estudianteId) {
        if (ADMIN.equalsIgnoreCase(rol == null ? "" : rol)) {
            return;
        }
        requiereEstudiante(rol, estudianteId);
        if (propietarioId == null || !propietarioId.equals(estudianteId)) {
            throw new AccesoDenegadoException("El recurso no pertenece al estudiante autenticado");
        }
    }

    private Map<String, Object> verificarFilas(int filas, String mensaje) {
        if (filas == 0) {
            throw new RecursoNoEncontradoException(mensaje);
        }
        return Map.of("filas", filas);
    }

    private Long valorLong(Object valor) {
        return valor instanceof Number numero ? numero.longValue() : null;
    }
}

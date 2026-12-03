package com.universidad.assistant.service;

import com.universidad.assistant.dto.ConocimientoRequest;
import com.universidad.assistant.dto.PreguntaRequest;
import com.universidad.assistant.dto.PreguntaResponse;
import com.universidad.assistant.exception.AccesoDenegadoException;
import com.universidad.assistant.exception.RecursoNoEncontradoException;
import com.universidad.assistant.llm.LlmClient;
import com.universidad.assistant.llm.LlmException;
import com.universidad.assistant.repository.BaseConocimientoRepository;
import com.universidad.assistant.repository.HistorialRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AsistenteService {

    private static final String ADMIN = "ADMIN";
    private static final String ESTUDIANTE = "ESTUDIANTE";

    private final LlmClient llmClient;
    private final ClienteServicios clienteServicios;
    private final BaseConocimientoRepository conocimientoRepository;
    private final HistorialRepository historialRepository;

    public AsistenteService(LlmClient llmClient,
                            ClienteServicios clienteServicios,
                            BaseConocimientoRepository conocimientoRepository,
                            HistorialRepository historialRepository) {
        this.llmClient = llmClient;
        this.clienteServicios = clienteServicios;
        this.conocimientoRepository = conocimientoRepository;
        this.historialRepository = historialRepository;
    }

    public PreguntaResponse preguntar(PreguntaRequest dto, String autorizacion, String rol, Long estudianteId) {
        String pregunta = dto.pregunta().trim();
        Intencion intencion = detectar(pregunta);
        String contexto = construirContexto(intencion, pregunta, autorizacion, rol, estudianteId);
        String respuesta;

        try {
            respuesta = llmClient.completar(INSTRUCCIONES,
                    "Pregunta del estudiante: " + pregunta + "\n\nContexto disponible:\n" + contexto);
        } catch (LlmException ex) {
            respuesta = respuestaLocal(intencion, pregunta, contexto);
        }

        Long historialId = guardarHistorial(estudianteId, pregunta, respuesta, intencion.name());
        return new PreguntaResponse(respuesta, intencion.name(), fuente(intencion), historialId);
    }

    public List<Map<String, Object>> listarConocimiento() {
        return conocimientoRepository.listar();
    }

    public Map<String, Object> crearConocimiento(ConocimientoRequest dto, String rol) {
        requiereAdmin(rol);
        return Map.of("id", conocimientoRepository.crear(
                dto.categoria(), dto.pregunta(), dto.respuesta(), dto.palabrasClave()));
    }

    public Map<String, Object> actualizarConocimiento(Long id, ConocimientoRequest dto, String rol) {
        requiereAdmin(rol);
        boolean activa = dto.activa() == null || dto.activa();
        int filas = conocimientoRepository.actualizar(id, dto.categoria(), dto.pregunta(),
                dto.respuesta(), dto.palabrasClave(), activa);
        if (filas == 0) {
            throw new RecursoNoEncontradoException("No se encontró el registro de conocimiento");
        }
        return Map.of("filas", filas);
    }

    public Map<String, Object> eliminarConocimiento(Long id, String rol) {
        requiereAdmin(rol);
        int filas = conocimientoRepository.eliminar(id);
        if (filas == 0) {
            throw new RecursoNoEncontradoException("No se encontró el registro de conocimiento");
        }
        return Map.of("filas", filas);
    }

    public List<Map<String, Object>> listarHistorial(String rol, Long estudianteId) {
        String rolNormalizado = rol == null ? "" : rol;
        if (ADMIN.equalsIgnoreCase(rolNormalizado) && estudianteId == null) {
            return historialRepository.listar();
        }
        if (estudianteId == null) {
            throw new AccesoDenegadoException("No se identificó al estudiante autenticado");
        }
        if (!ADMIN.equalsIgnoreCase(rolNormalizado) && !ESTUDIANTE.equalsIgnoreCase(rolNormalizado)) {
            throw new AccesoDenegadoException("Rol no autorizado para consultar el historial");
        }
        return historialRepository.listarPorEstudiante(estudianteId);
    }

    private static final String INSTRUCCIONES = """
            Eres el asistente institucional de una universidad. Responde en español,
            de forma breve y amable. Usa SOLO la información del contexto proporcionado.
            Si el contexto no contiene datos suficientes, di que no lo sabes y sugiere
            contactar a secretaría. Nunca inventes notas, fechas ni datos personales.
            """;

    private static final Set<String> PALABRAS_VACIAS = Set.of(
            "como", "cual", "donde", "para", "por", "una", "los", "las", "del", "que",
            "con", "hay", "mis", "mia", "estoy", "tengo", "tiene", "cuales", "cuando");

    private Intencion detectar(String pregunta) {
        String texto = normalizar(pregunta);
        if (texto.contains("reclamo") || texto.contains("reclamar")) {
            return Intencion.CONOCIMIENTO;
        }
        if (texto.contains("nota") || texto.contains("calificacion") || texto.contains("promedio")) {
            return Intencion.NOTAS;
        }
        if ((texto.contains("inscripcion") || texto.contains("inscribir") || texto.contains("inscribo")
                || texto.contains("inscrito") || texto.contains("matricula"))
                && (texto.contains("mia") || texto.contains("mis") || texto.contains("estoy")
                || texto.contains("tengo"))) {
            return Intencion.INSCRIPCIONES;
        }
        if (texto.contains("anuncio") || texto.contains("convocatoria") || texto.contains("noticia")) {
            return Intencion.ANUNCIOS;
        }
        if (texto.contains("aula") || texto.contains("salon") || texto.contains("recinto")
                || texto.contains("ubicacion") || texto.contains("donde queda")) {
            return Intencion.AULAS;
        }
        return Intencion.CONOCIMIENTO;
    }

    private String construirContexto(Intencion intencion, String pregunta, String autorizacion,
                                     String rol, Long estudianteId) {
        try {
            return switch (intencion) {
                case NOTAS -> estudianteId == null
                        ? "No se identificó al estudiante."
                        : formatear(clienteServicios.listar(
                                "academic", "/api/academic/notas/mias", autorizacion, rol, estudianteId));
                case INSCRIPCIONES -> estudianteId == null
                        ? "No se identificó al estudiante."
                        : formatear(clienteServicios.listar(
                                "academic", "/api/academic/inscripciones/mias", autorizacion, rol, estudianteId));
                case ANUNCIOS -> formatear(clienteServicios.listar(
                        "announcement", "/api/announcements", autorizacion, rol, estudianteId));
                case AULAS -> formatear(clienteServicios.listar(
                        "campus", "/api/campus/recintos", autorizacion, rol, estudianteId))
                        + "\n" + formatear(clienteServicios.listar(
                                "campus", "/api/campus/aulas", autorizacion, rol, estudianteId));
                case CONOCIMIENTO -> conocimientoRepository.buscar(pregunta).stream()
                        .map(fila -> String.valueOf(fila.get("respuesta")))
                        .collect(Collectors.joining("\n"));
            };
        } catch (Exception ex) {
            return "No fue posible consultar la información solicitada.";
        }
    }

    private String formatear(Object cuerpo) {
        List<Map<String, Object>> filas = extraerFilas(cuerpo);
        if (filas.isEmpty()) {
            return "Sin datos disponibles.";
        }
        return filas.stream()
                .map(fila -> fila.entrySet().stream()
                        .map(entrada -> entrada.getKey() + "=" + entrada.getValue())
                        .collect(Collectors.joining(", ")))
                .collect(Collectors.joining("\n"));
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> extraerFilas(Object cuerpo) {
        if (cuerpo instanceof Map<?, ?> mapa && mapa.get("datos") instanceof List<?> lista) {
            return lista.stream().filter(Map.class::isInstance).map(fila -> (Map<String, Object>) fila).toList();
        }
        if (cuerpo instanceof List<?> lista) {
            return lista.stream().filter(Map.class::isInstance).map(fila -> (Map<String, Object>) fila).toList();
        }
        return List.of();
    }

    private String fuente(Intencion intencion) {
        return switch (intencion) {
            case NOTAS, INSCRIPCIONES -> "academic-service";
            case ANUNCIOS -> "announcement-service";
            case AULAS -> "campus-service";
            case CONOCIMIENTO -> "base_conocimiento";
        };
    }

    private Long guardarHistorial(Long estudianteId, String pregunta, String respuesta, String intencion) {
        try {
            return historialRepository.guardar(
                    estudianteId == null ? 0L : estudianteId, pregunta, respuesta, intencion);
        } catch (Exception ex) {
            return null;
        }
    }

    private String normalizar(String texto) {
        return texto.toLowerCase(Locale.ROOT)
                .replace("á", "a").replace("é", "e").replace("í", "i")
                .replace("ó", "o").replace("ú", "u").replace("ñ", "n");
    }

    private String respuestaLocal(Intencion intencion, String pregunta, String contexto) {
        if (esContextoVacio(contexto)) {
            return "No tengo información suficiente para responder eso. Contacte a secretaría.";
        }
        String datos = filtrarContexto(contexto, pregunta);
        String texto = normalizar(pregunta);
        return switch (intencion) {
            case NOTAS -> {
                if (texto.contains("promedio")) {
                    yield "Su promedio es " + promedio(contexto) + " con " + contar(contexto)
                            + " notas registradas.";
                }
                if (texto.contains("cuantas") || texto.contains("cuantos")) {
                    yield "Tiene " + contar(contexto) + " notas registradas.\n" + datos;
                }
                yield "Según academic-service, sus notas son:\n" + datos;
            }
            case INSCRIPCIONES -> "Según academic-service, tiene " + contar(contexto)
                    + " inscripciones registradas.\n" + datos;
            case ANUNCIOS -> "Según announcement-service, hay " + contar(contexto)
                    + " anuncios disponibles.\n" + datos;
            case AULAS -> "Según campus-service, encontré estos datos:\n" + datos;
            case CONOCIMIENTO -> datos;
        };
    }

    private boolean esContextoVacio(String contexto) {
        if (contexto == null || contexto.isBlank()) {
            return true;
        }
        return contexto.lines().allMatch(linea -> linea.isBlank()
                || "Sin datos disponibles.".equals(linea.trim()));
    }

    private String filtrarContexto(String contexto, String pregunta) {
        List<String> lineas = List.of(contexto.split("\\R"));
        List<String> terminos = List.of(normalizar(pregunta).replaceAll("[^a-z0-9 ]", " ").split("\\s+"))
                .stream()
                .filter(termino -> termino.length() > 2 && !PALABRAS_VACIAS.contains(termino))
                .distinct()
                .toList();
        if (terminos.isEmpty()) {
            return lineas.stream().limit(5).collect(Collectors.joining("\n"));
        }
        List<String> coincidencias = lineas.stream()
                .filter(linea -> terminos.stream().anyMatch(termino -> normalizar(linea).contains(termino)))
                .limit(5)
                .toList();
        if (coincidencias.isEmpty()) {
            return lineas.stream().limit(5).collect(Collectors.joining("\n"));
        }
        return String.join("\n", coincidencias);
    }

    private long contar(String contexto) {
        return contexto.lines().filter(linea -> !linea.isBlank()).count();
    }

    private String promedio(String contexto) {
        List<Double> valores = new ArrayList<>();
        Matcher matcher = Pattern.compile("valor=([0-9]+(?:\\.[0-9]+)?)").matcher(contexto);
        while (matcher.find()) {
            valores.add(Double.valueOf(matcher.group(1)));
        }
        if (valores.isEmpty()) {
            return "no disponible";
        }
        double media = valores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        return String.format(Locale.ROOT, "%.2f", media);
    }

    private void requiereAdmin(String rol) {
        if (!ADMIN.equalsIgnoreCase(rol == null ? "" : rol)) {
            throw new AccesoDenegadoException("Se requiere el rol ADMIN");
        }
    }

    private enum Intencion {
        NOTAS,
        INSCRIPCIONES,
        ANUNCIOS,
        AULAS,
        CONOCIMIENTO
    }
}

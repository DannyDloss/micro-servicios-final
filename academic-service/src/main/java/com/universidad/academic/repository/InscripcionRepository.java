package com.universidad.academic.repository;

import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InscripcionRepository {

    private final SimpleJdbcCall crear;
    private final SimpleJdbcCall obtener;
    private final SimpleJdbcCall listar;
    private final SimpleJdbcCall listarPorEstudiante;
    private final SimpleJdbcCall actualizar;
    private final SimpleJdbcCall retirar;
    private final SimpleJdbcCall eliminar;

    public InscripcionRepository(DataSource dataSource) {
        this.crear = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_crear_inscripcion")
                .declareParameters(
                        new SqlParameter("p_estudiante_id", Types.BIGINT),
                        new SqlParameter("p_materia_id", Types.BIGINT),
                        new SqlParameter("p_periodo", Types.VARCHAR),
                        new SqlParameter("p_fecha_inscripcion", Types.DATE),
                        new SqlOutParameter("p_id", Types.BIGINT));

        this.obtener = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_obtener_inscripcion")
                .declareParameters(new SqlParameter("p_id", Types.BIGINT))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.listar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_listar_inscripciones")
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.listarPorEstudiante = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_listar_inscripciones_por_estudiante")
                .declareParameters(new SqlParameter("p_estudiante_id", Types.BIGINT))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.actualizar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_actualizar_inscripcion")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlParameter("p_periodo", Types.VARCHAR),
                        new SqlParameter("p_estado", Types.VARCHAR),
                        new SqlOutParameter("p_filas", Types.INTEGER));

        this.retirar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_retirar_inscripcion")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlOutParameter("p_filas", Types.INTEGER));

        this.eliminar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_eliminar_inscripcion")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlOutParameter("p_filas", Types.INTEGER));
    }

    public Long crear(Long estudianteId, Long materiaId, String periodo, LocalDate fechaInscripcion) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_estudiante_id", estudianteId)
                .addValue("p_materia_id", materiaId)
                .addValue("p_periodo", periodo)
                .addValue("p_fecha_inscripcion", fechaInscripcion);
        return ((Number) crear.execute(parametros).get("p_id")).longValue();
    }

    public Optional<Map<String, Object>> obtener(Long id) {
        List<Map<String, Object>> filas = filas(obtener.execute(new MapSqlParameterSource("p_id", id)));
        return filas.isEmpty() ? Optional.empty() : Optional.of(filas.get(0));
    }

    public List<Map<String, Object>> listar() {
        return filas(listar.execute(new MapSqlParameterSource()));
    }

    public List<Map<String, Object>> listarPorEstudiante(Long estudianteId) {
        MapSqlParameterSource parametros = new MapSqlParameterSource("p_estudiante_id", estudianteId);
        return filas(listarPorEstudiante.execute(parametros));
    }

    public int actualizar(Long id, String periodo, String estado) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_id", id)
                .addValue("p_periodo", periodo)
                .addValue("p_estado", estado);
        return ((Number) actualizar.execute(parametros).get("p_filas")).intValue();
    }

    public int retirar(Long id) {
        MapSqlParameterSource parametros = new MapSqlParameterSource("p_id", id);
        return ((Number) retirar.execute(parametros).get("p_filas")).intValue();
    }

    public int eliminar(Long id) {
        MapSqlParameterSource parametros = new MapSqlParameterSource("p_id", id);
        return ((Number) eliminar.execute(parametros).get("p_filas")).intValue();
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> filas(Map<String, Object> resultado) {
        return (List<Map<String, Object>>) resultado.get("resultado");
    }
}

package com.universidad.campus.repository;

import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Types;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class AulaRepository {

    private final SimpleJdbcCall crear;
    private final SimpleJdbcCall obtener;
    private final SimpleJdbcCall listar;
    private final SimpleJdbcCall listarPorRecinto;
    private final SimpleJdbcCall ubicacion;
    private final SimpleJdbcCall actualizar;
    private final SimpleJdbcCall eliminar;

    public AulaRepository(DataSource dataSource) {
        this.crear = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_crear_aula")
                .declareParameters(
                        new SqlParameter("p_recinto_id", Types.BIGINT),
                        new SqlParameter("p_codigo", Types.VARCHAR),
                        new SqlParameter("p_edificio", Types.VARCHAR),
                        new SqlParameter("p_piso", Types.INTEGER),
                        new SqlParameter("p_capacidad", Types.INTEGER),
                        new SqlParameter("p_latitud", Types.DECIMAL),
                        new SqlParameter("p_longitud", Types.DECIMAL),
                        new SqlOutParameter("p_id", Types.BIGINT));

        this.obtener = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_obtener_aula")
                .declareParameters(new SqlParameter("p_id", Types.BIGINT))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.listar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_listar_aulas")
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.listarPorRecinto = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_listar_aulas_por_recinto")
                .declareParameters(new SqlParameter("p_recinto_id", Types.BIGINT))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.ubicacion = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_obtener_ubicacion_aula")
                .declareParameters(new SqlParameter("p_id", Types.BIGINT))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.actualizar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_actualizar_aula")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlParameter("p_recinto_id", Types.BIGINT),
                        new SqlParameter("p_codigo", Types.VARCHAR),
                        new SqlParameter("p_edificio", Types.VARCHAR),
                        new SqlParameter("p_piso", Types.INTEGER),
                        new SqlParameter("p_capacidad", Types.INTEGER),
                        new SqlParameter("p_latitud", Types.DECIMAL),
                        new SqlParameter("p_longitud", Types.DECIMAL),
                        new SqlParameter("p_activa", Types.BOOLEAN),
                        new SqlOutParameter("p_filas", Types.INTEGER));

        this.eliminar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_eliminar_aula")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlOutParameter("p_filas", Types.INTEGER));
    }

    public Long crear(Long recintoId, String codigo, String edificio, int piso, int capacidad,
                      BigDecimal latitud, BigDecimal longitud) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_recinto_id", recintoId)
                .addValue("p_codigo", codigo)
                .addValue("p_edificio", edificio)
                .addValue("p_piso", piso)
                .addValue("p_capacidad", capacidad)
                .addValue("p_latitud", latitud)
                .addValue("p_longitud", longitud);
        return ((Number) crear.execute(parametros).get("p_id")).longValue();
    }

    public Optional<Map<String, Object>> obtener(Long id) {
        List<Map<String, Object>> filas = filas(obtener.execute(new MapSqlParameterSource("p_id", id)));
        return filas.isEmpty() ? Optional.empty() : Optional.of(filas.get(0));
    }

    public List<Map<String, Object>> listar() {
        return filas(listar.execute(new MapSqlParameterSource()));
    }

    public List<Map<String, Object>> listarPorRecinto(Long recintoId) {
        MapSqlParameterSource parametros = new MapSqlParameterSource("p_recinto_id", recintoId);
        return filas(listarPorRecinto.execute(parametros));
    }

    public Optional<Map<String, Object>> obtenerUbicacion(Long id) {
        List<Map<String, Object>> filas = filas(ubicacion.execute(new MapSqlParameterSource("p_id", id)));
        return filas.isEmpty() ? Optional.empty() : Optional.of(filas.get(0));
    }

    public int actualizar(Long id, Long recintoId, String codigo, String edificio, int piso,
                          int capacidad, BigDecimal latitud, BigDecimal longitud, boolean activa) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_id", id)
                .addValue("p_recinto_id", recintoId)
                .addValue("p_codigo", codigo)
                .addValue("p_edificio", edificio)
                .addValue("p_piso", piso)
                .addValue("p_capacidad", capacidad)
                .addValue("p_latitud", latitud)
                .addValue("p_longitud", longitud)
                .addValue("p_activa", activa);
        return ((Number) actualizar.execute(parametros).get("p_filas")).intValue();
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

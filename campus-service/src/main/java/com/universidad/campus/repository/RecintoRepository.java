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
public class RecintoRepository {

    private final SimpleJdbcCall crear;
    private final SimpleJdbcCall obtener;
    private final SimpleJdbcCall listar;
    private final SimpleJdbcCall cercano;
    private final SimpleJdbcCall actualizar;
    private final SimpleJdbcCall eliminar;

    public RecintoRepository(DataSource dataSource) {
        this.crear = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_crear_recinto")
                .declareParameters(
                        new SqlParameter("p_nombre", Types.VARCHAR),
                        new SqlParameter("p_ciudad", Types.VARCHAR),
                        new SqlParameter("p_latitud", Types.DECIMAL),
                        new SqlParameter("p_longitud", Types.DECIMAL),
                        new SqlOutParameter("p_id", Types.BIGINT));

        this.obtener = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_obtener_recinto")
                .declareParameters(new SqlParameter("p_id", Types.BIGINT))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.listar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_listar_recintos")
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.cercano = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_recinto_mas_cercano")
                .declareParameters(
                        new SqlParameter("p_latitud", Types.DECIMAL),
                        new SqlParameter("p_longitud", Types.DECIMAL))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.actualizar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_actualizar_recinto")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlParameter("p_nombre", Types.VARCHAR),
                        new SqlParameter("p_ciudad", Types.VARCHAR),
                        new SqlParameter("p_latitud", Types.DECIMAL),
                        new SqlParameter("p_longitud", Types.DECIMAL),
                        new SqlParameter("p_activo", Types.BOOLEAN),
                        new SqlOutParameter("p_filas", Types.INTEGER));

        this.eliminar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_eliminar_recinto")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlOutParameter("p_filas", Types.INTEGER));
    }

    public Long crear(String nombre, String ciudad, BigDecimal latitud, BigDecimal longitud) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_nombre", nombre)
                .addValue("p_ciudad", ciudad)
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

    public Optional<Map<String, Object>> cercano(BigDecimal latitud, BigDecimal longitud) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_latitud", latitud)
                .addValue("p_longitud", longitud);
        List<Map<String, Object>> filas = filas(cercano.execute(parametros));
        return filas.isEmpty() ? Optional.empty() : Optional.of(filas.get(0));
    }

    public int actualizar(Long id, String nombre, String ciudad, BigDecimal latitud,
                          BigDecimal longitud, boolean activo) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_id", id)
                .addValue("p_nombre", nombre)
                .addValue("p_ciudad", ciudad)
                .addValue("p_latitud", latitud)
                .addValue("p_longitud", longitud)
                .addValue("p_activo", activo);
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

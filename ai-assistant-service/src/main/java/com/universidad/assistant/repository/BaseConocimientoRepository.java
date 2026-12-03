package com.universidad.assistant.repository;

import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class BaseConocimientoRepository {

    private final SimpleJdbcCall crear;
    private final SimpleJdbcCall obtener;
    private final SimpleJdbcCall listar;
    private final SimpleJdbcCall buscar;
    private final SimpleJdbcCall actualizar;
    private final SimpleJdbcCall eliminar;

    public BaseConocimientoRepository(DataSource dataSource) {
        this.crear = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_crear_conocimiento")
                .declareParameters(
                        new SqlParameter("p_categoria", Types.VARCHAR),
                        new SqlParameter("p_pregunta", Types.VARCHAR),
                        new SqlParameter("p_respuesta", Types.VARCHAR),
                        new SqlParameter("p_palabras_clave", Types.VARCHAR),
                        new SqlOutParameter("p_id", Types.BIGINT));

        this.obtener = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_obtener_conocimiento")
                .declareParameters(new SqlParameter("p_id", Types.BIGINT))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.listar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_listar_conocimiento")
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.buscar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_buscar_base_conocimiento")
                .declareParameters(new SqlParameter("p_texto", Types.VARCHAR))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.actualizar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_actualizar_conocimiento")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlParameter("p_categoria", Types.VARCHAR),
                        new SqlParameter("p_pregunta", Types.VARCHAR),
                        new SqlParameter("p_respuesta", Types.VARCHAR),
                        new SqlParameter("p_palabras_clave", Types.VARCHAR),
                        new SqlParameter("p_activa", Types.BOOLEAN),
                        new SqlOutParameter("p_filas", Types.INTEGER));

        this.eliminar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_eliminar_conocimiento")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlOutParameter("p_filas", Types.INTEGER));
    }

    public Long crear(String categoria, String pregunta, String respuesta, String palabrasClave) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_categoria", categoria)
                .addValue("p_pregunta", pregunta)
                .addValue("p_respuesta", respuesta)
                .addValue("p_palabras_clave", palabrasClave);
        return ((Number) crear.execute(parametros).get("p_id")).longValue();
    }

    public Optional<Map<String, Object>> obtener(Long id) {
        List<Map<String, Object>> filas = filas(obtener.execute(new MapSqlParameterSource("p_id", id)));
        return filas.isEmpty() ? Optional.empty() : Optional.of(filas.get(0));
    }

    public List<Map<String, Object>> listar() {
        return filas(listar.execute(new MapSqlParameterSource()));
    }

    public List<Map<String, Object>> buscar(String texto) {
        MapSqlParameterSource parametros = new MapSqlParameterSource("p_texto", texto);
        return filas(buscar.execute(parametros));
    }

    public int actualizar(Long id, String categoria, String pregunta, String respuesta,
                          String palabrasClave, boolean activa) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_id", id)
                .addValue("p_categoria", categoria)
                .addValue("p_pregunta", pregunta)
                .addValue("p_respuesta", respuesta)
                .addValue("p_palabras_clave", palabrasClave)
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

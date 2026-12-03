package com.universidad.auth.repository;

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
public class UsuarioRepository {

    private final SimpleJdbcCall crear;
    private final SimpleJdbcCall obtener;
    private final SimpleJdbcCall obtenerPorUsername;
    private final SimpleJdbcCall listar;
    private final SimpleJdbcCall actualizar;
    private final SimpleJdbcCall eliminar;

    public UsuarioRepository(DataSource dataSource) {
        this.crear = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_crear_usuario")
                .declareParameters(
                        new SqlParameter("p_username", Types.VARCHAR),
                        new SqlParameter("p_password_hash", Types.VARCHAR),
                        new SqlParameter("p_rol", Types.VARCHAR),
                        new SqlParameter("p_estudiante_id", Types.BIGINT),
                        new SqlOutParameter("p_id", Types.BIGINT));

        this.obtener = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_obtener_usuario")
                .declareParameters(new SqlParameter("p_id", Types.BIGINT))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.obtenerPorUsername = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_obtener_usuario_por_username")
                .declareParameters(new SqlParameter("p_username", Types.VARCHAR))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.listar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_listar_usuarios")
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.actualizar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_actualizar_usuario")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlParameter("p_username", Types.VARCHAR),
                        new SqlParameter("p_password_hash", Types.VARCHAR),
                        new SqlParameter("p_rol", Types.VARCHAR),
                        new SqlParameter("p_estudiante_id", Types.BIGINT),
                        new SqlParameter("p_activo", Types.BOOLEAN),
                        new SqlOutParameter("p_filas", Types.INTEGER));

        this.eliminar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_eliminar_usuario")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlOutParameter("p_filas", Types.INTEGER));
    }

    public Long crear(String username, String passwordHash, String rol, Long estudianteId) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_username", username)
                .addValue("p_password_hash", passwordHash)
                .addValue("p_rol", rol)
                .addValue("p_estudiante_id", estudianteId);
        return ((Number) crear.execute(parametros).get("p_id")).longValue();
    }

    public Optional<Map<String, Object>> obtener(Long id) {
        return primero(obtener, new MapSqlParameterSource("p_id", id));
    }

    public Optional<Map<String, Object>> obtenerPorUsername(String username) {
        return primero(obtenerPorUsername, new MapSqlParameterSource("p_username", username));
    }

    public List<Map<String, Object>> listar() {
        return filas(listar.execute(new MapSqlParameterSource()));
    }

    public int actualizar(Long id, String username, String passwordHash, String rol,
                          Long estudianteId, boolean activo) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_id", id)
                .addValue("p_username", username)
                .addValue("p_password_hash", passwordHash)
                .addValue("p_rol", rol)
                .addValue("p_estudiante_id", estudianteId)
                .addValue("p_activo", activo);
        return ((Number) actualizar.execute(parametros).get("p_filas")).intValue();
    }

    public int eliminar(Long id) {
        MapSqlParameterSource parametros = new MapSqlParameterSource("p_id", id);
        return ((Number) eliminar.execute(parametros).get("p_filas")).intValue();
    }

    private Optional<Map<String, Object>> primero(SimpleJdbcCall llamada, MapSqlParameterSource parametros) {
        List<Map<String, Object>> resultado = filas(llamada.execute(parametros));
        return resultado.isEmpty() ? Optional.empty() : Optional.of(resultado.get(0));
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> filas(Map<String, Object> resultado) {
        return (List<Map<String, Object>>) resultado.get("resultado");
    }
}

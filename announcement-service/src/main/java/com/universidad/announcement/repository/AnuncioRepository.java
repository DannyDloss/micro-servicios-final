package com.universidad.announcement.repository;

import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class AnuncioRepository {

    private final SimpleJdbcCall crear;
    private final SimpleJdbcCall obtener;
    private final SimpleJdbcCall listar;
    private final SimpleJdbcCall listarVigentes;
    private final SimpleJdbcCall actualizar;
    private final SimpleJdbcCall eliminar;

    public AnuncioRepository(DataSource dataSource) {
        this.crear = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_crear_anuncio")
                .declareParameters(
                        new SqlParameter("p_titulo", Types.VARCHAR),
                        new SqlParameter("p_contenido", Types.VARCHAR),
                        new SqlParameter("p_fecha_publicacion", Types.TIMESTAMP),
                        new SqlParameter("p_recinto_id", Types.BIGINT),
                        new SqlParameter("p_vigente", Types.BOOLEAN),
                        new SqlParameter("p_creado_por", Types.BIGINT),
                        new SqlOutParameter("p_id", Types.BIGINT));

        this.obtener = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_obtener_anuncio")
                .declareParameters(new SqlParameter("p_id", Types.BIGINT))
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.listar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_listar_anuncios")
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.listarVigentes = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_listar_anuncios_vigentes")
                .returningResultSet("resultado", new ColumnMapRowMapper());

        this.actualizar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_actualizar_anuncio")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlParameter("p_titulo", Types.VARCHAR),
                        new SqlParameter("p_contenido", Types.VARCHAR),
                        new SqlParameter("p_fecha_publicacion", Types.TIMESTAMP),
                        new SqlParameter("p_recinto_id", Types.BIGINT),
                        new SqlParameter("p_vigente", Types.BOOLEAN),
                        new SqlOutParameter("p_filas", Types.INTEGER));

        this.eliminar = new SimpleJdbcCall(dataSource)
                .withProcedureName("sp_eliminar_anuncio")
                .declareParameters(
                        new SqlParameter("p_id", Types.BIGINT),
                        new SqlOutParameter("p_filas", Types.INTEGER));
    }

    public Long crear(String titulo, String contenido, LocalDateTime fechaPublicacion,
                      Long recintoId, boolean vigente, Long creadoPor) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_titulo", titulo)
                .addValue("p_contenido", contenido)
                .addValue("p_fecha_publicacion", fechaPublicacion)
                .addValue("p_recinto_id", recintoId)
                .addValue("p_vigente", vigente)
                .addValue("p_creado_por", creadoPor);
        return ((Number) crear.execute(parametros).get("p_id")).longValue();
    }

    public Optional<Map<String, Object>> obtener(Long id) {
        List<Map<String, Object>> filas = filas(obtener.execute(new MapSqlParameterSource("p_id", id)));
        return filas.isEmpty() ? Optional.empty() : Optional.of(filas.get(0));
    }

    public List<Map<String, Object>> listar() {
        return filas(listar.execute(new MapSqlParameterSource()));
    }

    public List<Map<String, Object>> listarVigentes() {
        return filas(listarVigentes.execute(new MapSqlParameterSource()));
    }

    public int actualizar(Long id, String titulo, String contenido, LocalDateTime fechaPublicacion,
                          Long recintoId, boolean vigente) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("p_id", id)
                .addValue("p_titulo", titulo)
                .addValue("p_contenido", contenido)
                .addValue("p_fecha_publicacion", fechaPublicacion)
                .addValue("p_recinto_id", recintoId)
                .addValue("p_vigente", vigente);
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

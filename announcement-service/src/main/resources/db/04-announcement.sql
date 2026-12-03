USE announcement_db;

DROP PROCEDURE IF EXISTS sp_crear_anuncio;
DROP PROCEDURE IF EXISTS sp_obtener_anuncio;
DROP PROCEDURE IF EXISTS sp_listar_anuncios;
DROP PROCEDURE IF EXISTS sp_listar_anuncios_vigentes;
DROP PROCEDURE IF EXISTS sp_actualizar_anuncio;
DROP PROCEDURE IF EXISTS sp_eliminar_anuncio;
DROP TABLE IF EXISTS anuncio;

CREATE TABLE anuncio (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    contenido TEXT NOT NULL,
    fecha_publicacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    recinto_id BIGINT NULL,
    vigente BOOLEAN NOT NULL DEFAULT TRUE,
    creado_por BIGINT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

DELIMITER //

CREATE PROCEDURE sp_crear_anuncio(
    IN p_titulo VARCHAR(150),
    IN p_contenido TEXT,
    IN p_fecha_publicacion DATETIME,
    IN p_recinto_id BIGINT,
    IN p_vigente BOOLEAN,
    IN p_creado_por BIGINT,
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO anuncio (titulo, contenido, fecha_publicacion, recinto_id, vigente, creado_por)
    VALUES (p_titulo, p_contenido, p_fecha_publicacion, p_recinto_id, p_vigente, p_creado_por);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_anuncio(IN p_id BIGINT)
BEGIN
    SELECT id, titulo, contenido, fecha_publicacion, recinto_id, vigente, creado_por,
           fecha_creacion, fecha_actualizacion
    FROM anuncio WHERE id = p_id;
END//

CREATE PROCEDURE sp_listar_anuncios()
BEGIN
    SELECT id, titulo, contenido, fecha_publicacion, recinto_id, vigente, creado_por
    FROM anuncio ORDER BY fecha_publicacion DESC;
END//

CREATE PROCEDURE sp_listar_anuncios_vigentes()
BEGIN
    SELECT id, titulo, contenido, fecha_publicacion, recinto_id, creado_por
    FROM anuncio
    WHERE vigente = TRUE
    ORDER BY fecha_publicacion DESC;
END//

CREATE PROCEDURE sp_actualizar_anuncio(
    IN p_id BIGINT,
    IN p_titulo VARCHAR(150),
    IN p_contenido TEXT,
    IN p_fecha_publicacion DATETIME,
    IN p_recinto_id BIGINT,
    IN p_vigente BOOLEAN,
    OUT p_filas INT
)
BEGIN
    UPDATE anuncio
    SET titulo = p_titulo,
        contenido = p_contenido,
        fecha_publicacion = p_fecha_publicacion,
        recinto_id = p_recinto_id,
        vigente = p_vigente
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_anuncio(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE FROM anuncio WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

DELIMITER ;

INSERT INTO anuncio (titulo, contenido, fecha_publicacion, recinto_id, vigente, creado_por) VALUES
('Apertura de matrícula 2026-01', 'El proceso de matrícula está abierto hasta el 31 de enero. Consulte el portal estudiantil para inscribirse.', '2026-01-05 09:00:00', NULL, TRUE, 1),
('Horarios de laboratorio', 'Los laboratorios del recinto Santo Domingo permanecerán abiertos de 8:00 a 18:00 durante el semestre.', '2026-01-10 10:30:00', 1, TRUE, 1),
('Reclamo de notas', 'El plazo para reclamos de notas del periodo anterior finaliza el 15 de febrero. Presente su solicitud en secretaría.', '2026-01-15 11:00:00', NULL, TRUE, 1),
('Mantenimiento en el recinto Santiago', 'El edificio B del recinto Santiago estará cerrado el 20 de enero por mantenimiento preventivo.', '2026-01-16 08:15:00', 2, FALSE, 1),
('Convocatoria de becas', 'Se encuentra abierta la convocatoria de becas de excelencia académica para el periodo 2026-01.', '2026-01-18 14:00:00', NULL, TRUE, 1);

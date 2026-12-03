USE assistant_db;

DROP PROCEDURE IF EXISTS sp_crear_conocimiento;
DROP PROCEDURE IF EXISTS sp_obtener_conocimiento;
DROP PROCEDURE IF EXISTS sp_listar_conocimiento;
DROP PROCEDURE IF EXISTS sp_buscar_base_conocimiento;
DROP PROCEDURE IF EXISTS sp_actualizar_conocimiento;
DROP PROCEDURE IF EXISTS sp_eliminar_conocimiento;
DROP PROCEDURE IF EXISTS sp_guardar_historial;
DROP PROCEDURE IF EXISTS sp_obtener_historial;
DROP PROCEDURE IF EXISTS sp_listar_historial;
DROP PROCEDURE IF EXISTS sp_listar_historial_por_estudiante;
DROP PROCEDURE IF EXISTS sp_actualizar_historial;
DROP PROCEDURE IF EXISTS sp_eliminar_historial;
DROP TABLE IF EXISTS historial;
DROP TABLE IF EXISTS base_conocimiento;

CREATE TABLE base_conocimiento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    categoria VARCHAR(80) NOT NULL,
    pregunta VARCHAR(255) NOT NULL,
    respuesta TEXT NOT NULL,
    palabras_clave VARCHAR(255) NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FULLTEXT KEY ft_conocimiento (pregunta, palabras_clave, respuesta)
) ENGINE=InnoDB;

CREATE TABLE historial (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    estudiante_id BIGINT NOT NULL,
    pregunta TEXT NOT NULL,
    respuesta TEXT NOT NULL,
    intencion VARCHAR(50) NOT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

DELIMITER //

CREATE PROCEDURE sp_crear_conocimiento(
    IN p_categoria VARCHAR(80),
    IN p_pregunta VARCHAR(255),
    IN p_respuesta TEXT,
    IN p_palabras_clave VARCHAR(255),
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO base_conocimiento (categoria, pregunta, respuesta, palabras_clave)
    VALUES (p_categoria, p_pregunta, p_respuesta, p_palabras_clave);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_conocimiento(IN p_id BIGINT)
BEGIN
    SELECT id, categoria, pregunta, respuesta, palabras_clave, activa, fecha_actualizacion
    FROM base_conocimiento WHERE id = p_id;
END//

CREATE PROCEDURE sp_listar_conocimiento()
BEGIN
    SELECT id, categoria, pregunta, respuesta, palabras_clave, activa
    FROM base_conocimiento ORDER BY categoria, pregunta;
END//

CREATE PROCEDURE sp_buscar_base_conocimiento(IN p_texto VARCHAR(255))
BEGIN
    DECLARE v_resto VARCHAR(255);
    DECLARE v_palabra VARCHAR(64);
    DECLARE v_busqueda VARCHAR(500) DEFAULT '';
    DECLARE v_texto VARCHAR(255);

    SET v_texto = LOWER(TRIM(p_texto));
    SET v_resto = v_texto;

    WHILE CHAR_LENGTH(v_resto) > 0 DO
        SET v_resto = TRIM(v_resto);
        IF LOCATE(' ', v_resto) > 0 THEN
            SET v_palabra = SUBSTRING_INDEX(v_resto, ' ', 1);
            SET v_resto = SUBSTRING(v_resto, CHAR_LENGTH(v_palabra) + 1);
        ELSE
            SET v_palabra = v_resto;
            SET v_resto = '';
        END IF;

        SET v_palabra = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(v_palabra,
                'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'), 'ñ', 'n');
        SET v_palabra = REGEXP_REPLACE(v_palabra, '[^a-z0-9]', '');

        IF CHAR_LENGTH(v_palabra) > 2
           AND v_palabra NOT IN ('como', 'cual', 'donde', 'para', 'por', 'una', 'los',
                                'las', 'del', 'que', 'con', 'hay', 'mis', 'mia', 'estoy') THEN
            SET v_busqueda = CONCAT(v_busqueda, v_palabra, '* ');
        END IF;
    END WHILE;

    IF TRIM(v_busqueda) = '' THEN
        SET v_busqueda = v_texto;
    END IF;

    SELECT id, categoria, pregunta, respuesta, palabras_clave,
           MATCH(pregunta, palabras_clave, respuesta)
               AGAINST (v_busqueda IN BOOLEAN MODE) AS relevancia
    FROM base_conocimiento
    WHERE activa = TRUE
      AND MATCH(pregunta, palabras_clave, respuesta)
          AGAINST (v_busqueda IN BOOLEAN MODE)
    ORDER BY relevancia DESC
    LIMIT 5;
END//

CREATE PROCEDURE sp_actualizar_conocimiento(
    IN p_id BIGINT,
    IN p_categoria VARCHAR(80),
    IN p_pregunta VARCHAR(255),
    IN p_respuesta TEXT,
    IN p_palabras_clave VARCHAR(255),
    IN p_activa BOOLEAN,
    OUT p_filas INT
)
BEGIN
    UPDATE base_conocimiento
    SET categoria = p_categoria,
        pregunta = p_pregunta,
        respuesta = p_respuesta,
        palabras_clave = p_palabras_clave,
        activa = p_activa
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_conocimiento(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE FROM base_conocimiento WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_guardar_historial(
    IN p_estudiante_id BIGINT,
    IN p_pregunta TEXT,
    IN p_respuesta TEXT,
    IN p_intencion VARCHAR(50),
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO historial (estudiante_id, pregunta, respuesta, intencion)
    VALUES (p_estudiante_id, p_pregunta, p_respuesta, p_intencion);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_historial(IN p_id BIGINT)
BEGIN
    SELECT id, estudiante_id, pregunta, respuesta, intencion, fecha
    FROM historial WHERE id = p_id;
END//

CREATE PROCEDURE sp_listar_historial()
BEGIN
    SELECT id, estudiante_id, pregunta, respuesta, intencion, fecha
    FROM historial ORDER BY fecha DESC;
END//

CREATE PROCEDURE sp_listar_historial_por_estudiante(IN p_estudiante_id BIGINT)
BEGIN
    SELECT id, estudiante_id, pregunta, respuesta, intencion, fecha
    FROM historial
    WHERE estudiante_id = p_estudiante_id
    ORDER BY fecha DESC;
END//

CREATE PROCEDURE sp_actualizar_historial(
    IN p_id BIGINT,
    IN p_pregunta TEXT,
    IN p_respuesta TEXT,
    IN p_intencion VARCHAR(50),
    OUT p_filas INT
)
BEGIN
    UPDATE historial
    SET pregunta = p_pregunta, respuesta = p_respuesta, intencion = p_intencion
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_historial(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE FROM historial WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

DELIMITER ;

INSERT INTO base_conocimiento (categoria, pregunta, respuesta, palabras_clave) VALUES
('Inscripción', '¿Cómo me inscribo en una materia?',
 'Ingrese al portal estudiantil, seleccione el periodo académico, elija la materia y confirme la inscripción antes de la fecha límite.',
 'inscribir inscribo inscrito inscripcion inscripciones materia portal periodo matricula'),
('Retiro de materias', '¿Cómo retiro una materia?',
 'Solicite el retiro desde el portal en el módulo de inscripciones durante las dos primeras semanas del semestre o preséntese en secretaría.',
 'retirar retiro retire materia baja semestre secretaria inscripcion'),
('Reclamo de notas', '¿Cómo reclamo una nota?',
 'Presente una solicitud escrita en secretaría dentro de los quince días hábiles posteriores a la publicación de la nota, adjuntando el comprobante correspondiente.',
 'reclamo reclamar nota notas calificacion secretaria plazo comprobante'),
('Becas', '¿Qué becas están disponibles?',
 'La universidad ofrece becas de excelencia académica y becas por necesidad económica. La convocatoria y los requisitos se publican en anuncios oficiales.',
 'beca becas excelencia economica convocatoria convocatorias requisitos'),
('Horarios', '¿Dónde consulto mi horario de clases?',
 'Su horario se encuentra en el portal estudiantil, en el módulo de inscripciones, y también puede consultarlo en el anuncio de horarios vigente.',
 'horario horarios clases consultar portal inscripciones calendario');

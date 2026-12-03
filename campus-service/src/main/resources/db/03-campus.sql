USE campus_db;

DROP PROCEDURE IF EXISTS sp_crear_aula;
DROP PROCEDURE IF EXISTS sp_obtener_aula;
DROP PROCEDURE IF EXISTS sp_listar_aulas;
DROP PROCEDURE IF EXISTS sp_listar_aulas_por_recinto;
DROP PROCEDURE IF EXISTS sp_obtener_ubicacion_aula;
DROP PROCEDURE IF EXISTS sp_actualizar_aula;
DROP PROCEDURE IF EXISTS sp_eliminar_aula;
DROP PROCEDURE IF EXISTS sp_crear_recinto;
DROP PROCEDURE IF EXISTS sp_obtener_recinto;
DROP PROCEDURE IF EXISTS sp_listar_recintos;
DROP PROCEDURE IF EXISTS sp_recinto_mas_cercano;
DROP PROCEDURE IF EXISTS sp_actualizar_recinto;
DROP PROCEDURE IF EXISTS sp_eliminar_recinto;
DROP TABLE IF EXISTS aula;
DROP TABLE IF EXISTS recinto;

CREATE TABLE recinto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    ciudad VARCHAR(100) NOT NULL,
    latitud DECIMAL(10,7) NOT NULL,
    longitud DECIMAL(10,7) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_recinto_latitud CHECK (latitud BETWEEN -90 AND 90),
    CONSTRAINT chk_recinto_longitud CHECK (longitud BETWEEN -180 AND 180)
) ENGINE=InnoDB;

CREATE TABLE aula (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recinto_id BIGINT NOT NULL,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    edificio VARCHAR(80) NOT NULL,
    piso INT NOT NULL,
    capacidad INT NOT NULL,
    latitud DECIMAL(10,7) NOT NULL,
    longitud DECIMAL(10,7) NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_aula_recinto FOREIGN KEY (recinto_id) REFERENCES recinto(id),
    CONSTRAINT chk_aula_latitud CHECK (latitud BETWEEN -90 AND 90),
    CONSTRAINT chk_aula_longitud CHECK (longitud BETWEEN -180 AND 180),
    CONSTRAINT chk_aula_piso CHECK (piso BETWEEN -2 AND 20),
    CONSTRAINT chk_aula_capacidad CHECK (capacidad > 0)
) ENGINE=InnoDB;

DELIMITER //

CREATE PROCEDURE sp_crear_recinto(
    IN p_nombre VARCHAR(100),
    IN p_ciudad VARCHAR(100),
    IN p_latitud DECIMAL(10,7),
    IN p_longitud DECIMAL(10,7),
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO recinto (nombre, ciudad, latitud, longitud)
    VALUES (p_nombre, p_ciudad, p_latitud, p_longitud);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_recinto(IN p_id BIGINT)
BEGIN
    SELECT id, nombre, ciudad, latitud, longitud, activo, fecha_creacion, fecha_actualizacion
    FROM recinto WHERE id = p_id;
END//

CREATE PROCEDURE sp_listar_recintos()
BEGIN
    SELECT id, nombre, ciudad, latitud, longitud, activo
    FROM recinto WHERE activo = TRUE ORDER BY nombre;
END//

CREATE PROCEDURE sp_recinto_mas_cercano(IN p_latitud DECIMAL(10,7), IN p_longitud DECIMAL(10,7))
BEGIN
    SELECT r.id, r.nombre, r.ciudad, r.latitud, r.longitud,
           (6371 * ACOS(LEAST(1, GREATEST(-1,
               COS(RADIANS(p_latitud)) * COS(RADIANS(r.latitud))
               * COS(RADIANS(r.longitud) - RADIANS(p_longitud))
               + SIN(RADIANS(p_latitud)) * SIN(RADIANS(r.latitud))
           )))) AS distancia_km
    FROM recinto r
    WHERE r.activo = TRUE
    ORDER BY distancia_km ASC
    LIMIT 1;
END//

CREATE PROCEDURE sp_actualizar_recinto(
    IN p_id BIGINT,
    IN p_nombre VARCHAR(100),
    IN p_ciudad VARCHAR(100),
    IN p_latitud DECIMAL(10,7),
    IN p_longitud DECIMAL(10,7),
    IN p_activo BOOLEAN,
    OUT p_filas INT
)
BEGIN
    UPDATE recinto
    SET nombre = p_nombre, ciudad = p_ciudad, latitud = p_latitud,
        longitud = p_longitud, activo = p_activo
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_recinto(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE FROM aula WHERE recinto_id = p_id;
    DELETE FROM recinto WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_crear_aula(
    IN p_recinto_id BIGINT,
    IN p_codigo VARCHAR(30),
    IN p_edificio VARCHAR(80),
    IN p_piso INT,
    IN p_capacidad INT,
    IN p_latitud DECIMAL(10,7),
    IN p_longitud DECIMAL(10,7),
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO aula (recinto_id, codigo, edificio, piso, capacidad, latitud, longitud)
    VALUES (p_recinto_id, p_codigo, p_edificio, p_piso, p_capacidad, p_latitud, p_longitud);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_aula(IN p_id BIGINT)
BEGIN
    SELECT a.id, a.recinto_id, a.codigo, a.edificio, a.piso, a.capacidad,
           a.latitud, a.longitud, a.activa, a.fecha_creacion, a.fecha_actualizacion
    FROM aula a WHERE a.id = p_id;
END//

CREATE PROCEDURE sp_listar_aulas()
BEGIN
    SELECT a.id, a.recinto_id, r.nombre AS recinto, a.codigo, a.edificio,
           a.piso, a.capacidad, a.latitud, a.longitud, a.activa
    FROM aula a
    INNER JOIN recinto r ON a.recinto_id = r.id
    ORDER BY r.nombre, a.edificio, a.piso, a.codigo;
END//

CREATE PROCEDURE sp_listar_aulas_por_recinto(IN p_recinto_id BIGINT)
BEGIN
    SELECT id, recinto_id, codigo, edificio, piso, capacidad, latitud, longitud, activa
    FROM aula
    WHERE recinto_id = p_recinto_id AND activa = TRUE
    ORDER BY edificio, piso, codigo;
END//

CREATE PROCEDURE sp_obtener_ubicacion_aula(IN p_id BIGINT)
BEGIN
    SELECT a.id, a.codigo, a.latitud, a.longitud, a.edificio, a.piso,
           a.recinto_id, r.nombre AS recinto
    FROM aula a
    INNER JOIN recinto r ON a.recinto_id = r.id
    WHERE a.id = p_id;
END//

CREATE PROCEDURE sp_actualizar_aula(
    IN p_id BIGINT,
    IN p_recinto_id BIGINT,
    IN p_codigo VARCHAR(30),
    IN p_edificio VARCHAR(80),
    IN p_piso INT,
    IN p_capacidad INT,
    IN p_latitud DECIMAL(10,7),
    IN p_longitud DECIMAL(10,7),
    IN p_activa BOOLEAN,
    OUT p_filas INT
)
BEGIN
    UPDATE aula
    SET recinto_id = p_recinto_id, codigo = p_codigo, edificio = p_edificio,
        piso = p_piso, capacidad = p_capacidad, latitud = p_latitud,
        longitud = p_longitud, activa = p_activa
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_aula(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE FROM aula WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

DELIMITER ;

INSERT INTO recinto (nombre, ciudad, latitud, longitud) VALUES
('Recinto Santo Domingo', 'Santo Domingo', 18.4861000, -69.9312000),
('Recinto Santiago', 'Santiago de los Caballeros', 19.4517000, -70.6970000);

INSERT INTO aula (recinto_id, codigo, edificio, piso, capacidad, latitud, longitud) VALUES
(1, 'SD-A-101', 'Edificio A', 1, 40, 18.4861500, -69.9312300),
(1, 'SD-A-102', 'Edificio A', 1, 35, 18.4861700, -69.9312600),
(1, 'SD-B-201', 'Edificio B', 2, 50, 18.4862200, -69.9311800),
(1, 'SD-B-202', 'Edificio B', 2, 30, 18.4862400, -69.9311500),
(1, 'SD-C-301', 'Edificio C', 3, 60, 18.4862800, -69.9312900),
(2, 'ST-A-101', 'Edificio A', 1, 45, 19.4517500, -70.6970500),
(2, 'ST-A-102', 'Edificio A', 1, 35, 19.4517800, -70.6970800),
(2, 'ST-B-201', 'Edificio B', 2, 55, 19.4518200, -70.6969600),
(2, 'ST-B-202', 'Edificio B', 2, 32, 19.4518500, -70.6969900),
(2, 'ST-C-301', 'Edificio C', 3, 65, 19.4518900, -70.6971200);

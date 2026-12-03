USE auth_db;

DROP PROCEDURE IF EXISTS sp_crear_usuario;
DROP PROCEDURE IF EXISTS sp_obtener_usuario;
DROP PROCEDURE IF EXISTS sp_listar_usuarios;
DROP PROCEDURE IF EXISTS sp_actualizar_usuario;
DROP PROCEDURE IF EXISTS sp_eliminar_usuario;
DROP PROCEDURE IF EXISTS sp_obtener_usuario_por_username;
DROP TABLE IF EXISTS usuario;

CREATE TABLE usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    estudiante_id BIGINT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_usuario_rol CHECK (rol IN ('ESTUDIANTE', 'ADMIN'))
) ENGINE=InnoDB;

DELIMITER //

CREATE PROCEDURE sp_crear_usuario(
    IN p_username VARCHAR(50),
    IN p_password_hash VARCHAR(100),
    IN p_rol VARCHAR(20),
    IN p_estudiante_id BIGINT,
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO usuario (username, password_hash, rol, estudiante_id)
    VALUES (p_username, p_password_hash, p_rol, p_estudiante_id);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_usuario(IN p_id BIGINT)
BEGIN
    SELECT id, username, password_hash, rol, estudiante_id, activo, fecha_creacion, fecha_actualizacion
    FROM usuario
    WHERE id = p_id;
END//

CREATE PROCEDURE sp_obtener_usuario_por_username(IN p_username VARCHAR(50))
BEGIN
    SELECT id, username, password_hash, rol, estudiante_id, activo, fecha_creacion, fecha_actualizacion
    FROM usuario
    WHERE username = p_username;
END//

CREATE PROCEDURE sp_listar_usuarios()
BEGIN
    SELECT id, username, rol, estudiante_id, activo, fecha_creacion
    FROM usuario
    ORDER BY id;
END//

CREATE PROCEDURE sp_actualizar_usuario(
    IN p_id BIGINT,
    IN p_username VARCHAR(50),
    IN p_password_hash VARCHAR(100),
    IN p_rol VARCHAR(20),
    IN p_estudiante_id BIGINT,
    IN p_activo BOOLEAN,
    OUT p_filas INT
)
BEGIN
    UPDATE usuario
    SET username = p_username,
        password_hash = p_password_hash,
        rol = p_rol,
        estudiante_id = p_estudiante_id,
        activo = p_activo
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_usuario(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE FROM usuario WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

DELIMITER ;

INSERT INTO usuario (username, password_hash, rol, estudiante_id) VALUES
('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ADMIN', NULL),
('estudiante1', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 1),
('estudiante2', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 2),
('estudiante3', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 3),
('estudiante4', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 4),
('estudiante5', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 5),
('estudiante6', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 6),
('estudiante7', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 7),
('estudiante8', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 8),
('estudiante9', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 9),
('estudiante10', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ESTUDIANTE', 10);

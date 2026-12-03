USE academic_db;

DROP PROCEDURE IF EXISTS sp_crear_nota;
DROP PROCEDURE IF EXISTS sp_obtener_nota;
DROP PROCEDURE IF EXISTS sp_listar_notas;
DROP PROCEDURE IF EXISTS sp_listar_notas_por_estudiante;
DROP PROCEDURE IF EXISTS sp_actualizar_nota;
DROP PROCEDURE IF EXISTS sp_eliminar_nota;
DROP PROCEDURE IF EXISTS sp_crear_inscripcion;
DROP PROCEDURE IF EXISTS sp_obtener_inscripcion;
DROP PROCEDURE IF EXISTS sp_listar_inscripciones;
DROP PROCEDURE IF EXISTS sp_listar_inscripciones_por_estudiante;
DROP PROCEDURE IF EXISTS sp_actualizar_inscripcion;
DROP PROCEDURE IF EXISTS sp_retirar_inscripcion;
DROP PROCEDURE IF EXISTS sp_eliminar_inscripcion;
DROP PROCEDURE IF EXISTS sp_crear_materia;
DROP PROCEDURE IF EXISTS sp_obtener_materia;
DROP PROCEDURE IF EXISTS sp_listar_materias;
DROP PROCEDURE IF EXISTS sp_actualizar_materia;
DROP PROCEDURE IF EXISTS sp_eliminar_materia;
DROP PROCEDURE IF EXISTS sp_crear_estudiante;
DROP PROCEDURE IF EXISTS sp_obtener_estudiante;
DROP PROCEDURE IF EXISTS sp_listar_estudiantes;
DROP PROCEDURE IF EXISTS sp_actualizar_estudiante;
DROP PROCEDURE IF EXISTS sp_eliminar_estudiante;
DROP TABLE IF EXISTS nota;
DROP TABLE IF EXISTS inscripcion;
DROP TABLE IF EXISTS materia;
DROP TABLE IF EXISTS estudiante;

CREATE TABLE estudiante (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    matricula VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(80) NOT NULL,
    apellido VARCHAR(80) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE materia (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    creditos INT NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_materia_creditos CHECK (creditos BETWEEN 1 AND 12)
) ENGINE=InnoDB;

CREATE TABLE inscripcion (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    estudiante_id BIGINT NOT NULL,
    materia_id BIGINT NOT NULL,
    periodo VARCHAR(20) NOT NULL,
    fecha_inscripcion DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
    CONSTRAINT fk_inscripcion_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiante(id),
    CONSTRAINT fk_inscripcion_materia FOREIGN KEY (materia_id) REFERENCES materia(id),
    CONSTRAINT chk_inscripcion_estado CHECK (estado IN ('ACTIVA', 'RETIRADA', 'COMPLETADA')),
    CONSTRAINT uk_inscripcion UNIQUE (estudiante_id, materia_id, periodo)
) ENGINE=InnoDB;

CREATE TABLE nota (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inscripcion_id BIGINT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    valor DECIMAL(5,2) NOT NULL,
    fecha_registro DATE NOT NULL,
    CONSTRAINT fk_nota_inscripcion FOREIGN KEY (inscripcion_id) REFERENCES inscripcion(id),
    CONSTRAINT chk_nota_tipo CHECK (tipo IN ('PARCIAL', 'TAREA', 'EXAMEN', 'FINAL')),
    CONSTRAINT chk_nota_valor CHECK (valor >= 0 AND valor <= 100)
) ENGINE=InnoDB;

DELIMITER //

CREATE PROCEDURE sp_crear_estudiante(
    IN p_matricula VARCHAR(30),
    IN p_nombre VARCHAR(80),
    IN p_apellido VARCHAR(80),
    IN p_correo VARCHAR(120),
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO estudiante (matricula, nombre, apellido, correo)
    VALUES (p_matricula, p_nombre, p_apellido, p_correo);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_estudiante(IN p_id BIGINT)
BEGIN
    SELECT id, matricula, nombre, apellido, correo, activo, fecha_creacion, fecha_actualizacion
    FROM estudiante WHERE id = p_id;
END//

CREATE PROCEDURE sp_listar_estudiantes()
BEGIN
    SELECT id, matricula, nombre, apellido, correo, activo
    FROM estudiante ORDER BY apellido, nombre;
END//

CREATE PROCEDURE sp_actualizar_estudiante(
    IN p_id BIGINT,
    IN p_matricula VARCHAR(30),
    IN p_nombre VARCHAR(80),
    IN p_apellido VARCHAR(80),
    IN p_correo VARCHAR(120),
    IN p_activo BOOLEAN,
    OUT p_filas INT
)
BEGIN
    UPDATE estudiante
    SET matricula = p_matricula, nombre = p_nombre, apellido = p_apellido,
        correo = p_correo, activo = p_activo
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_estudiante(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE n FROM nota n
    INNER JOIN inscripcion i ON n.inscripcion_id = i.id
    WHERE i.estudiante_id = p_id;
    DELETE FROM inscripcion WHERE estudiante_id = p_id;
    DELETE FROM estudiante WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_crear_materia(
    IN p_codigo VARCHAR(20),
    IN p_nombre VARCHAR(120),
    IN p_creditos INT,
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO materia (codigo, nombre, creditos)
    VALUES (p_codigo, p_nombre, p_creditos);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_materia(IN p_id BIGINT)
BEGIN
    SELECT id, codigo, nombre, creditos, activa, fecha_creacion, fecha_actualizacion
    FROM materia WHERE id = p_id;
END//

CREATE PROCEDURE sp_listar_materias()
BEGIN
    SELECT id, codigo, nombre, creditos, activa FROM materia ORDER BY codigo;
END//

CREATE PROCEDURE sp_actualizar_materia(
    IN p_id BIGINT,
    IN p_codigo VARCHAR(20),
    IN p_nombre VARCHAR(120),
    IN p_creditos INT,
    IN p_activa BOOLEAN,
    OUT p_filas INT
)
BEGIN
    UPDATE materia
    SET codigo = p_codigo, nombre = p_nombre, creditos = p_creditos, activa = p_activa
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_materia(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE n FROM nota n
    INNER JOIN inscripcion i ON n.inscripcion_id = i.id
    WHERE i.materia_id = p_id;
    DELETE FROM inscripcion WHERE materia_id = p_id;
    DELETE FROM materia WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_crear_inscripcion(
    IN p_estudiante_id BIGINT,
    IN p_materia_id BIGINT,
    IN p_periodo VARCHAR(20),
    IN p_fecha_inscripcion DATE,
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO inscripcion (estudiante_id, materia_id, periodo, fecha_inscripcion)
    VALUES (p_estudiante_id, p_materia_id, p_periodo, p_fecha_inscripcion);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_inscripcion(IN p_id BIGINT)
BEGIN
    SELECT id, estudiante_id, materia_id, periodo, fecha_inscripcion, estado
    FROM inscripcion WHERE id = p_id;
END//

CREATE PROCEDURE sp_listar_inscripciones()
BEGIN
    SELECT i.id, i.estudiante_id, e.nombre AS estudiante, i.materia_id,
           m.nombre AS materia, i.periodo, i.fecha_inscripcion, i.estado
    FROM inscripcion i
    INNER JOIN estudiante e ON i.estudiante_id = e.id
    INNER JOIN materia m ON i.materia_id = m.id
    ORDER BY i.periodo DESC, e.apellido, m.codigo;
END//

CREATE PROCEDURE sp_listar_inscripciones_por_estudiante(IN p_estudiante_id BIGINT)
BEGIN
    SELECT i.id, i.estudiante_id, i.materia_id, m.codigo AS codigo_materia,
           m.nombre AS materia, m.creditos, i.periodo, i.fecha_inscripcion, i.estado
    FROM inscripcion i
    INNER JOIN materia m ON i.materia_id = m.id
    WHERE i.estudiante_id = p_estudiante_id
    ORDER BY i.periodo DESC, m.codigo;
END//

CREATE PROCEDURE sp_actualizar_inscripcion(
    IN p_id BIGINT,
    IN p_periodo VARCHAR(20),
    IN p_estado VARCHAR(20),
    OUT p_filas INT
)
BEGIN
    UPDATE inscripcion
    SET periodo = p_periodo, estado = p_estado
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_retirar_inscripcion(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    UPDATE inscripcion
    SET estado = 'RETIRADA'
    WHERE id = p_id AND estado <> 'RETIRADA';
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_inscripcion(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE FROM nota WHERE inscripcion_id = p_id;
    DELETE FROM inscripcion WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_crear_nota(
    IN p_inscripcion_id BIGINT,
    IN p_tipo VARCHAR(20),
    IN p_valor DECIMAL(5,2),
    IN p_fecha_registro DATE,
    OUT p_id BIGINT
)
BEGIN
    INSERT INTO nota (inscripcion_id, tipo, valor, fecha_registro)
    VALUES (p_inscripcion_id, p_tipo, p_valor, p_fecha_registro);
    SET p_id = LAST_INSERT_ID();
END//

CREATE PROCEDURE sp_obtener_nota(IN p_id BIGINT)
BEGIN
    SELECT id, inscripcion_id, tipo, valor, fecha_registro FROM nota WHERE id = p_id;
END//

CREATE PROCEDURE sp_listar_notas()
BEGIN
    SELECT n.id, n.inscripcion_id, i.estudiante_id, m.nombre AS materia,
           n.tipo, n.valor, n.fecha_registro
    FROM nota n
    INNER JOIN inscripcion i ON n.inscripcion_id = i.id
    INNER JOIN materia m ON i.materia_id = m.id
    ORDER BY n.fecha_registro DESC;
END//

CREATE PROCEDURE sp_listar_notas_por_estudiante(IN p_estudiante_id BIGINT)
BEGIN
    SELECT n.id, n.inscripcion_id, i.estudiante_id, i.materia_id,
           m.nombre AS materia, i.periodo, n.tipo, n.valor, n.fecha_registro
    FROM nota n
    INNER JOIN inscripcion i ON n.inscripcion_id = i.id
    INNER JOIN materia m ON i.materia_id = m.id
    WHERE i.estudiante_id = p_estudiante_id
    ORDER BY i.periodo DESC, m.codigo, n.fecha_registro;
END//

CREATE PROCEDURE sp_actualizar_nota(
    IN p_id BIGINT,
    IN p_tipo VARCHAR(20),
    IN p_valor DECIMAL(5,2),
    IN p_fecha_registro DATE,
    OUT p_filas INT
)
BEGIN
    UPDATE nota
    SET tipo = p_tipo, valor = p_valor, fecha_registro = p_fecha_registro
    WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

CREATE PROCEDURE sp_eliminar_nota(IN p_id BIGINT, OUT p_filas INT)
BEGIN
    DELETE FROM nota WHERE id = p_id;
    SET p_filas = ROW_COUNT();
END//

DELIMITER ;

INSERT INTO estudiante (matricula, nombre, apellido, correo) VALUES
('MAT-001', 'Ana', 'Ramírez', 'ana.ramirez@universidad.edu'),
('MAT-002', 'Luis', 'Castillo', 'luis.castillo@universidad.edu'),
('MAT-003', 'María', 'Fernández', 'maria.fernandez@universidad.edu'),
('MAT-004', 'Juan', 'Pérez', 'juan.perez@universidad.edu'),
('MAT-005', 'Sofía', 'Torres', 'sofia.torres@universidad.edu'),
('MAT-006', 'Carlos', 'Medina', 'carlos.medina@universidad.edu'),
('MAT-007', 'Valeria', 'Sosa', 'valeria.sosa@universidad.edu'),
('MAT-008', 'Miguel', 'Reyes', 'miguel.reyes@universidad.edu'),
('MAT-009', 'Camila', 'Vargas', 'camila.vargas@universidad.edu'),
('MAT-010', 'Andrés', 'López', 'andres.lopez@universidad.edu');

INSERT INTO materia (codigo, nombre, creditos) VALUES
('MAT101', 'Cálculo I', 4),
('MAT102', 'Álgebra Lineal', 3),
('MAT103', 'Programación I', 4),
('MAT104', 'Base de Datos', 4),
('MAT105', 'Redes', 3),
('MAT106', 'Ingeniería de Software', 3);

INSERT INTO inscripcion (estudiante_id, materia_id, periodo, fecha_inscripcion) VALUES
(1, 1, '2026-01', '2026-01-15'), (1, 3, '2026-01', '2026-01-15'),
(2, 1, '2026-01', '2026-01-16'), (2, 4, '2026-01', '2026-01-16'),
(3, 2, '2026-01', '2026-01-17'), (3, 3, '2026-01', '2026-01-17'),
(4, 4, '2026-01', '2026-01-18'), (4, 5, '2026-01', '2026-01-18'),
(5, 1, '2026-01', '2026-01-19'), (5, 6, '2026-01', '2026-01-19'),
(6, 2, '2026-01', '2026-01-20'), (6, 5, '2026-01', '2026-01-20'),
(7, 3, '2026-01', '2026-01-21'), (7, 6, '2026-01', '2026-01-21'),
(8, 1, '2026-01', '2026-01-22'), (8, 4, '2026-01', '2026-01-22'),
(9, 2, '2026-01', '2026-01-23'), (9, 6, '2026-01', '2026-01-23'),
(10, 3, '2026-01', '2026-01-24'), (10, 5, '2026-01', '2026-01-24');

INSERT INTO nota (inscripcion_id, tipo, valor, fecha_registro) VALUES
(1, 'PARCIAL', 85.50, '2026-02-10'), (1, 'FINAL', 90.00, '2026-03-05'),
(2, 'TAREA', 92.00, '2026-02-12'), (2, 'FINAL', 88.00, '2026-03-06'),
(3, 'PARCIAL', 76.00, '2026-02-10'), (4, 'EXAMEN', 81.50, '2026-02-20'),
(5, 'PARCIAL', 89.00, '2026-02-11'), (6, 'FINAL', 93.00, '2026-03-07'),
(7, 'TAREA', 78.00, '2026-02-13'), (8, 'EXAMEN', 84.00, '2026-02-21'),
(9, 'PARCIAL', 95.00, '2026-02-14'), (10, 'FINAL', 91.00, '2026-03-08'),
(11, 'TAREA', 80.00, '2026-02-15'), (12, 'EXAMEN', 77.50, '2026-02-22'),
(13, 'PARCIAL', 86.00, '2026-02-16'), (14, 'FINAL', 89.50, '2026-03-09'),
(15, 'TAREA', 73.00, '2026-02-17'), (16, 'EXAMEN', 82.00, '2026-02-23'),
(17, 'PARCIAL', 90.00, '2026-02-18'), (18, 'FINAL', 94.00, '2026-03-10'),
(19, 'TAREA', 79.00, '2026-02-19'), (20, 'EXAMEN', 87.00, '2026-02-24');

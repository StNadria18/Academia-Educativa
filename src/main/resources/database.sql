-- =====================================================================
--  ACADEMIA INSTITUCIONAL  |  Script de base de datos (MySQL 8)
--  Ejecutar de arriba hacia abajo. Se puede volver a correr sin
--  duplicar datos (CREATE ... IF NOT EXISTS / INSERT idempotentes).
--
--  Orden:
--    1. Base de datos
--    2. Tablas (en orden de dependencia)
--    3. Datos semilla (secciones, usuarios, cursos, notas, asistencias)
--    4. Consultas de verificación (opcionales)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS bd_academia2
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bd_academia2;


-- =====================================================================
-- 2. TABLAS
-- =====================================================================

-- 2.1 Secciones
CREATE TABLE IF NOT EXISTS seccion (
    id_seccion      INT AUTO_INCREMENT PRIMARY KEY,
    nombre_seccion  VARCHAR(50) NOT NULL UNIQUE
);

-- 2.2 Usuarios (administrador, docentes y estudiantes)
--     Incluye DNI, teléfono y los campos de recuperación de contraseña.
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario    INT AUTO_INCREMENT PRIMARY KEY,
    codigo        VARCHAR(20)  NOT NULL UNIQUE,
    dni           VARCHAR(8)   UNIQUE,
    nombre        VARCHAR(100) NOT NULL,
    telefono      VARCHAR(15),
    correo        VARCHAR(100) NOT NULL UNIQUE,
    contrasena    VARCHAR(100) NOT NULL,
    rol           VARCHAR(30)  NOT NULL,            -- Administrador | Docente | Estudiante
    estado        VARCHAR(20)  DEFAULT 'ACTIVO',
    reset_token   VARCHAR(100) NULL,                -- recuperar contraseña
    token_expira  DATETIME     NULL,
    id_seccion    INT          NULL,
    CONSTRAINT fk_usuario_seccion
        FOREIGN KEY (id_seccion) REFERENCES seccion(id_seccion)
        ON DELETE SET NULL
);

-- 2.3 Cursos
CREATE TABLE IF NOT EXISTS cursos (
    id_curso      INT AUTO_INCREMENT PRIMARY KEY,
    codigo_curso  VARCHAR(20)  NOT NULL UNIQUE,
    nombre_curso  VARCHAR(100) NOT NULL,
    id_docente    INT          NULL,
    CONSTRAINT fk_curso_docente
        FOREIGN KEY (id_docente) REFERENCES usuarios(id_usuario)
        ON DELETE SET NULL
);

-- 2.4 Notas (Nota 1, Nota 2, Nota 3 y promedio final)
--     Las notas son NULL mientras el docente no las registre:
--     la pantalla del estudiante muestra "-" / "Sin nota".
--     Un alumno tiene UN solo registro de notas por curso.
CREATE TABLE IF NOT EXISTS notas (
    id_nota     INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno   INT    NOT NULL,
    id_curso    INT    NOT NULL,
    nota1       DOUBLE NULL,
    nota2       DOUBLE NULL,
    nota3       DOUBLE NULL,
    nota_final  DOUBLE NULL,
    CONSTRAINT uk_nota_alumno_curso UNIQUE (id_alumno, id_curso),
    CONSTRAINT fk_nota_alumno
        FOREIGN KEY (id_alumno) REFERENCES usuarios(id_usuario)
        ON DELETE CASCADE,
    CONSTRAINT fk_nota_curso
        FOREIGN KEY (id_curso) REFERENCES cursos(id_curso)
        ON DELETE CASCADE
);

-- 2.5 Asistencias
CREATE TABLE IF NOT EXISTS asistencias (
    id_asistencia  INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno      INT         NOT NULL,
    id_curso       INT         NOT NULL,
    fecha          DATE        NOT NULL,
    estado         VARCHAR(20) NOT NULL,            -- 'asistio' | 'no-asistio'
    CONSTRAINT fk_asistencia_alumno
        FOREIGN KEY (id_alumno) REFERENCES usuarios(id_usuario)
        ON DELETE CASCADE,
    CONSTRAINT fk_asistencia_curso
        FOREIGN KEY (id_curso) REFERENCES cursos(id_curso)
        ON DELETE CASCADE
);

-- 2.6 Materiales de curso (PDF subidos por el docente)
CREATE TABLE IF NOT EXISTS materiales_curso (
    id_material     INT AUTO_INCREMENT PRIMARY KEY,
    id_curso        INT          NOT NULL,
    nombre_archivo  VARCHAR(255) NOT NULL,
    ruta_archivo    VARCHAR(500) NOT NULL,
    fecha_subida    VARCHAR(50)  NOT NULL,
    CONSTRAINT fk_material_curso
        FOREIGN KEY (id_curso) REFERENCES cursos(id_curso)
        ON DELETE CASCADE
);

-- 2.7 Conversaciones privadas (mensajería)
CREATE TABLE IF NOT EXISTS conversaciones (
    id_conversacion  INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario_1     INT      NOT NULL,
    id_usuario_2     INT      NOT NULL,
    fecha_creacion   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_conversacion_usuario1
        FOREIGN KEY (id_usuario_1) REFERENCES usuarios(id_usuario)
        ON DELETE CASCADE,
    CONSTRAINT fk_conversacion_usuario2
        FOREIGN KEY (id_usuario_2) REFERENCES usuarios(id_usuario)
        ON DELETE CASCADE,
    CONSTRAINT uk_conversacion_usuarios UNIQUE (id_usuario_1, id_usuario_2),
    CONSTRAINT chk_conversacion_usuarios CHECK (id_usuario_1 <> id_usuario_2)
);

-- 2.8 Mensajes
CREATE TABLE IF NOT EXISTS mensajes (
    id_mensaje       INT AUTO_INCREMENT PRIMARY KEY,
    id_conversacion  INT      NOT NULL,
    id_remitente     INT      NOT NULL,
    contenido        TEXT     NOT NULL,
    fecha_envio      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    leido            BOOLEAN  NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_mensaje_conversacion
        FOREIGN KEY (id_conversacion) REFERENCES conversaciones(id_conversacion)
        ON DELETE CASCADE,
    CONSTRAINT fk_mensaje_remitente
        FOREIGN KEY (id_remitente) REFERENCES usuarios(id_usuario)
        ON DELETE CASCADE
);


-- =====================================================================
-- 3. DATOS SEMILLA
--    (se enlazan por código/nombre, no por números de id fijos)
-- =====================================================================

-- 3.1 Secciones
INSERT INTO seccion (nombre_seccion) VALUES
    ('Sección A'),
    ('Sección B'),
    ('Sección C')
ON DUPLICATE KEY UPDATE nombre_seccion = nombre_seccion;

-- 3.2 Usuarios (contraseña de prueba: 123)
INSERT INTO usuarios (codigo, dni, nombre, telefono, correo, contrasena, rol, estado, id_seccion)
VALUES
    ('U001', '00000001', 'Administrador General',  '999000111', 'admin@institucion.edu.pe',   '123', 'Administrador', 'ACTIVO', NULL),
    ('D001', '08500743', 'Prof. Max Moreno',       '987654321', 'docente@institucion.edu.pe', '123', 'Docente',       'ACTIVO', (SELECT id_seccion FROM seccion WHERE nombre_seccion = 'Sección A')),
    ('D002', '40112233', 'Prof. Alberto Moreno',   '912345678', 'alberto@institucion.edu.pe', '123', 'Docente',       'ACTIVO', (SELECT id_seccion FROM seccion WHERE nombre_seccion = 'Sección B')),
    ('E001', '72345678', 'Gian Pierre Paucar',     '955443322', 'alumno@institucion.edu.pe',  '123', 'Estudiante',    'ACTIVO', (SELECT id_seccion FROM seccion WHERE nombre_seccion = 'Sección A')),
    ('E002', '71223344', 'Juan Raúl Rodríguez',    '944332211', 'juan@institucion.edu.pe',    '123', 'Estudiante',    'ACTIVO', (SELECT id_seccion FROM seccion WHERE nombre_seccion = 'Sección A')),
    ('E003', '70998877', 'Andrea Sofía García',    '933221100', 'andrea@institucion.edu.pe',  '123', 'Estudiante',    'ACTIVO', (SELECT id_seccion FROM seccion WHERE nombre_seccion = 'Sección B'))
ON DUPLICATE KEY UPDATE correo = correo;

-- 3.3 Cursos
--     Aritmética y Comunicación -> Prof. Max Moreno (D001)
--     Historia                  -> Prof. Alberto Moreno (D002)
INSERT INTO cursos (codigo_curso, nombre_curso, id_docente) VALUES
    ('C001', 'Aritmética',   (SELECT id_usuario FROM usuarios WHERE codigo = 'D001')),
    ('C002', 'Comunicación', (SELECT id_usuario FROM usuarios WHERE codigo = 'D001')),
    ('C003', 'Historia',     (SELECT id_usuario FROM usuarios WHERE codigo = 'D002'))
ON DUPLICATE KEY UPDATE codigo_curso = codigo_curso;

-- 3.4 Notas de ejemplo (con las 3 notas; final = promedio de las 3)
INSERT IGNORE INTO notas (id_alumno, id_curso, nota1, nota2, nota3, nota_final) VALUES
    ((SELECT id_usuario FROM usuarios WHERE codigo = 'E001'), (SELECT id_curso FROM cursos WHERE codigo_curso = 'C001'), 16.0, 18.0, 17.0, 17.0),
    ((SELECT id_usuario FROM usuarios WHERE codigo = 'E001'), (SELECT id_curso FROM cursos WHERE codigo_curso = 'C002'), 14.0, 15.0, 14.5, 14.5),
    ((SELECT id_usuario FROM usuarios WHERE codigo = 'E002'), (SELECT id_curso FROM cursos WHERE codigo_curso = 'C001'), 12.0, 14.0, 13.0, 13.0);

-- 3.5 Asistencias de ejemplo (de hoy, sin repetirse al volver a ejecutar)
INSERT INTO asistencias (id_alumno, id_curso, fecha, estado)
SELECT u.id_usuario, c.id_curso, CURDATE(), v.estado
FROM (SELECT 'E001' AS cod_alumno, 'C001' AS cod_curso, 'asistio'    AS estado
      UNION ALL
      SELECT 'E002',               'C001',              'no-asistio') AS v
JOIN usuarios u ON u.codigo = v.cod_alumno
JOIN cursos   c ON c.codigo_curso = v.cod_curso
WHERE NOT EXISTS (
    SELECT 1 FROM asistencias a
    WHERE a.id_alumno = u.id_usuario
      AND a.id_curso  = c.id_curso
      AND a.fecha     = CURDATE()
);


-- =====================================================================
-- 4. VERIFICACIÓN (opcional)
-- =====================================================================
-- SELECT * FROM usuarios;
-- SELECT * FROM cursos;
-- SELECT * FROM notas;


-- =====================================================================
-- 5. SOLO SI TU BASE YA EXISTÍA (opcional)
--    "CREATE TABLE IF NOT EXISTS" no modifica tablas ya creadas.
--    Si tu notas actual no tiene la restricción de un registro por
--    alumno y curso, descomenta y ejecuta una sola vez:
-- =====================================================================
-- ALTER TABLE notas ADD CONSTRAINT uk_nota_alumno_curso UNIQUE (id_alumno, id_curso);
CREATE DATABASE IF NOT EXISTS gtics_semana
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE gtics_semana;

DROP TABLE IF EXISTS estudiantes;
DROP TABLE IF EXISTS cursos;

-- TABLA PADRE
CREATE TABLE cursos (
    id     INT          NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    codigo VARCHAR(20),
    PRIMARY KEY (id)
);

-- TABLA PRINCIPAL (con FK a cursos)
CREATE TABLE estudiantes (
    id             INT            NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100)   NOT NULL,
    apellido       VARCHAR(100),
    estado         VARCHAR(20)    NOT NULL DEFAULT 'activo',
    edad           INT,
    promedio       DECIMAL(4,2),
    fecha_registro DATE,
    curso_id       INT,
    PRIMARY KEY (id),
    FOREIGN KEY (curso_id) REFERENCES cursos(id)
);

-- DATOS DE PRUEBA
INSERT INTO cursos (nombre, codigo) VALUES
    ('Gestión de TICs',    'TEL137'),
    ('Redes de Datos',     'TEL201'),
    ('Programación Web',   'INF245');

INSERT INTO estudiantes (nombre, apellido, estado, edad, promedio, fecha_registro, curso_id) VALUES
    ('Juan',    'Pérez',    'activo',   20, 14.50, '2026-03-01', 1),
    ('María',   'García',   'activo',   22, 17.00, '2026-03-01', 1),
    ('Carlos',  'López',    'inactivo', 21, 11.00, '2026-03-02', 2),
    ('Ana',     'Torres',   'activo',   19, 18.50, '2026-03-02', 1),
    ('Luis',    'Mendoza',  'graduado', 24, 16.75, '2025-01-10', 3),
    ('Sofía',   'Ramírez',  'activo',   20, 15.00, '2026-03-05', 2);

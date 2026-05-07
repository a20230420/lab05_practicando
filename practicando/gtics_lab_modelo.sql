-- ============================================================
--  SCRIPT SQL — GTICS LAB MODELO
--  Base de datos: gtics_lab_modelo
--
--  Para usar en el lab:
--   1. Renombra el nombre de la BD y las tablas según el enunciado
--   2. Ajusta los campos según la tabla SQL que te den
--   3. Ejecuta este script en MySQL Workbench o DBeaver
-- ============================================================

CREATE DATABASE IF NOT EXISTS gtics_lab_modelo
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gtics_lab_modelo;

-- ── TABLA PADRE (Categorias / Equipos / etc.) ─────────────────
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS categorias;

CREATE TABLE categorias (
    id     INT          NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    area   VARCHAR(50)  NULL,
    PRIMARY KEY (id)
);

-- ── TABLA PRINCIPAL (Productos / APIs / Mascotas / etc.) ──────
CREATE TABLE productos (
    id             INT            NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(150)   NOT NULL,
    descripcion    VARCHAR(255)   NULL,
    estado         VARCHAR(20)    NOT NULL DEFAULT 'activo',
    precio         DECIMAL(12, 2) NULL,
    stock          INT            NULL,
    version        VARCHAR(20)    NULL,
    fecha_registro DATE           NOT NULL,
    categoria_id   INT            NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_producto_categoria
        FOREIGN KEY (categoria_id)
        REFERENCES categorias (id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- ── DATOS DE PRUEBA ────────────────────────────────────────────
INSERT INTO categorias (nombre, area) VALUES
    ('Backend',   'Desarrollo'),
    ('Frontend',  'Desarrollo'),
    ('Mobile',    'Desarrollo'),
    ('Data',      'Analytics'),
    ('DevOps',    'Infraestructura');

INSERT INTO productos (nombre, descripcion, estado, precio, stock, version, fecha_registro, categoria_id) VALUES
    ('API de Usuarios',     'Gestión de usuarios del sistema',   'activo',   150.00, 10, 'v2.1', '2026-01-10', 1),
    ('API de Pagos',        'Procesamiento de transacciones',    'activo',   300.00,  5, 'v1.4', '2026-01-15', 1),
    ('Dashboard Admin',     'Panel de administración web',       'activo',    80.00, 20, 'v3.0', '2026-02-01', 2),
    ('App Android',         'Aplicación móvil Android',          'inactivo',  50.00,  0, 'v1.0', '2026-02-10', 3),
    ('Pipeline de Datos',   'ETL y procesamiento batch',         'activo',   200.00,  3, 'v2.0', '2026-03-05', 4),
    ('API de Notificaciones','Envío de emails y SMS',            'deprecado', 90.00,  8, 'v1.1', '2026-03-20', 1),
    ('CI/CD Pipeline',      'Automatización de despliegues',     'activo',   120.00,  2, 'v1.5', '2026-04-01', 5),
    ('App iOS',             'Aplicación móvil iOS',              'activo',    75.00, 15, 'v2.3', '2026-04-15', 3);

-- ============================================================
--  NutriVida — Base de datos para XAMPP (MySQL / MariaDB + phpMyAdmin)
--  Funciona también en MySQL 8 normal.
--
--  Cómo cargarla en XAMPP:
--   1. Abre el XAMPP Control Panel y apreta "Start" en Apache y en MySQL.
--   2. Entra a http://localhost/phpmyadmin
--   3. Pestaña "Importar" > "Seleccionar archivo" > este archivo > botón "Importar".
--
--  ¡OJO! Borra y vuelve a crear la base nutrivida_db (con datos de prueba).
--
--  Tablas que usa el backend (no cambiarles el nombre):
--    usuarios          -> clientes (rol USER) y administradores (rol ADMIN)
--    planes            -> productos del catálogo, con su precio por sesión
--    reservas          -> compras/reservas de cada cliente (total y estado)
--    detalles_reserva  -> qué producto compró, a qué precio y cuántas sesiones
--    refresh_tokens    -> sesiones abiertas (JWT)
--
--  Vistas para revisar los datos en phpMyAdmin (solo lectura):
--    vista_productos, vista_clientes, vista_ventas
--
--  Usuarios de prueba (contraseñas guardadas como hash BCrypt):
--    admin@duocuc.cl            / Admin1234    -> ADMIN
--    paciente@gmail.com         / Paciente123  -> USER
--    camila@gmail.com           / Camila1234   -> USER
--    diego.munoz@outlook.com    / Paciente123  -> USER
--    valentina@duocuc.cl        / Paciente123  -> USER
--    matias.gonzalez@gmail.com  / Paciente123  -> USER
--  (los tres últimos son datos de prueba y comparten la contraseña Paciente123)
-- ============================================================

DROP DATABASE IF EXISTS nutrivida_db;
CREATE DATABASE nutrivida_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nutrivida_db;

-- ------------------------------------------------------------
-- Usuarios (pacientes y administradores)
-- ------------------------------------------------------------
CREATE TABLE usuarios (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(50)  NOT NULL,
    apellido        VARCHAR(50)  NOT NULL,
    correo          VARCHAR(100) NOT NULL,
    contrasena      VARCHAR(100) NOT NULL,          -- hash BCrypt (60 caracteres)
    fono            VARCHAR(15),
    fenac           DATE,
    especialidad    VARCHAR(20),
    modalidad       VARCHAR(20),
    peso            DOUBLE,
    estatura        INT,
    objetivo        VARCHAR(20),
    alergias        VARCHAR(150),
    rol             VARCHAR(10)  NOT NULL,
    fecha_registro  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_correo UNIQUE (correo),
    CONSTRAINT ck_usuarios_rol CHECK (rol IN ('USER', 'ADMIN'))
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- Planes del catálogo
-- ------------------------------------------------------------
CREATE TABLE planes (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(60)  NOT NULL,
    descripcion     VARCHAR(200) NOT NULL,
    precio          INT          NOT NULL,
    imagen          VARCHAR(255),
    info_adicional  VARCHAR(300),
    categoria       VARCHAR(20)  NOT NULL,
    modalidad       VARCHAR(20)  NOT NULL,
    duracion        INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_planes_precio CHECK (precio BETWEEN 1000 AND 500000),
    CONSTRAINT ck_planes_duracion CHECK (duracion BETWEEN 15 AND 120)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- Reservas (cabecera de cada compra del carrito)
-- ------------------------------------------------------------
CREATE TABLE reservas (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id  BIGINT       NOT NULL,
    fecha       DATETIME(6)  NOT NULL,
    medio_pago  VARCHAR(20)  NOT NULL,
    total       INT          NOT NULL,
    estado      VARCHAR(15)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_reservas_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT ck_reservas_estado CHECK (estado IN ('CONFIRMADA', 'ATENDIDA', 'ANULADA'))
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- Detalle de cada reserva (un registro por plan reservado).
-- Guarda nombre y precio del momento; si el plan se elimina, plan_id queda NULL.
-- ------------------------------------------------------------
CREATE TABLE detalles_reserva (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    reserva_id     BIGINT      NOT NULL,
    plan_id        BIGINT,
    nombre_plan    VARCHAR(60) NOT NULL,
    precio_sesion  INT         NOT NULL,
    sesiones       INT         NOT NULL,
    subtotal       INT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_detalles_reserva FOREIGN KEY (reserva_id)
        REFERENCES reservas (id) ON DELETE CASCADE,
    CONSTRAINT fk_detalles_plan FOREIGN KEY (plan_id)
        REFERENCES planes (id) ON DELETE SET NULL
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- Refresh tokens (sesiones activas). Se borran al cerrar sesión.
-- ------------------------------------------------------------
CREATE TABLE refresh_tokens (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    token       VARCHAR(64) NOT NULL,
    usuario_id  BIGINT      NOT NULL,
    expiracion  DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_token UNIQUE (token),
    CONSTRAINT fk_refresh_tokens_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ============================================================
--  Datos de prueba
-- ============================================================

INSERT INTO usuarios (id, nombre, apellido, correo, contrasena, fono, fenac, especialidad, modalidad,
                      peso, estatura, objetivo, alergias, rol, fecha_registro) VALUES
(1, 'Administrador', 'NutriVida', 'admin@duocuc.cl',
    '$2a$10$zJsIkqxcUC5sF7Yx1ejwW.foPpFAUlBLSwnv.p9yae0UA5XdqFpMS',
    '+56912345678', '1990-05-15', 'peso', 'presencial', 70, 170, 'habitos', '', 'ADMIN', NOW()),
(2, 'Paciente', 'De Prueba', 'paciente@gmail.com',
    '$2a$10$yVKieux7J35n7doSev3U0Ov126MdhiK9yRM39NwWRcmu9IlGN3CRC',
    '+56987654321', '1995-09-20', 'deportiva', 'online', 78, 176, 'rendimiento',
    'Intolerancia a la lactosa', 'USER', NOW()),
(3, 'Camila', 'Rojas Soto', 'camila@gmail.com',
    '$2a$10$T40HNUXcQdL.uKXHq9geN.E3oyO3FqLs8qvAKFmwnB/a1VROPBJ9.',
    '+56911112222', '1998-03-10', 'vegetariana', 'presencial', 65, 165, 'bajar', '', 'USER', NOW()),
(4, 'Diego', 'Muñoz Pérez', 'diego.munoz@outlook.com',
    '$2a$10$yVKieux7J35n7doSev3U0Ov126MdhiK9yRM39NwWRcmu9IlGN3CRC',
    '+56922223333', '1992-07-08', 'metabolica', 'online', 88, 178, 'controlar', 'Sin gluten', 'USER', NOW()),
(5, 'Valentina', 'Araya Díaz', 'valentina@duocuc.cl',
    '$2a$10$yVKieux7J35n7doSev3U0Ov126MdhiK9yRM39NwWRcmu9IlGN3CRC',
    '+56933334444', '2000-01-25', 'deportiva', 'presencial', 58, 162, 'rendimiento', '', 'USER', NOW()),
(6, 'Matías', 'González Reyes', 'matias.gonzalez@gmail.com',
    '$2a$10$yVKieux7J35n7doSev3U0Ov126MdhiK9yRM39NwWRcmu9IlGN3CRC',
    '+56944445555', '1988-11-30', 'peso', 'presencial', 95, 180, 'bajar', '', 'USER', NOW());

INSERT INTO planes (id, nombre, descripcion, precio, imagen, info_adicional, categoria, modalidad, duracion) VALUES
(1, 'Plan Control de Peso',
    'Seguimiento progresivo con medición periódica y ajuste de dieta cada sesión.',
    25000, '/img/control_de_peso.png',
    'Incluye control de peso y perímetros, plan alimentario personalizado en formato digital y contacto directo con tu nutricionista entre sesiones para resolver dudas.',
    'peso', 'ambas', 45),
(2, 'Plan Enfermedades Metabólicas',
    'Acompañamiento coordinado con tu médico tratante para diabetes, hipertensión y similares.',
    30000, '/img/enfermedad_metabolica.png',
    'Trabajamos en conjunto con el médico tratante, revisando exámenes y ajustando el plan alimentario a cada tratamiento. Incluye informe de avance mensual.',
    'metabolica', 'ambas', 45),
(3, 'Plan Nutrición Deportiva',
    'Energía y recuperación para tus entrenamientos, adaptado a tu disciplina.',
    28000, '/img/nutricion_deportiva.png',
    'Incluye plan de carga de energía según tu carga de entrenamiento, recomendaciones de hidratación y ajuste según etapa de competencia.',
    'deportiva', 'ambas', 45),
(4, 'Plan Vegetariano y Vegano',
    'Planes completos sin productos de origen animal, cuidando cada nutriente esencial.',
    26000, '/img/alimentacion_vegetariana.png',
    'Incluye control de nutrientes críticos (vitamina B12, hierro, proteína) y recetario base con opciones 100% vegetales.',
    'vegetariana', 'ambas', 45);

INSERT INTO reservas (id, usuario_id, fecha, medio_pago, total, estado) VALUES
(1, 2, '2026-11-20 10:30:00', 'debito', 56000, 'CONFIRMADA'),
(2, 3, '2026-11-22 16:00:00', 'transferencia', 77000, 'ATENDIDA'),
(3, 4, '2026-11-24 09:15:00', 'credito', 60000, 'CONFIRMADA'),
(4, 5, '2026-11-25 18:45:00', 'debito', 84000, 'CONFIRMADA'),
(5, 6, '2026-11-27 12:00:00', 'transferencia', 75000, 'ANULADA');

INSERT INTO detalles_reserva (reserva_id, plan_id, nombre_plan, precio_sesion, sesiones, subtotal) VALUES
(1, 3, 'Plan Nutrición Deportiva', 28000, 2, 56000),
(2, 1, 'Plan Control de Peso', 25000, 1, 25000),
(2, 4, 'Plan Vegetariano y Vegano', 26000, 2, 52000),
(3, 2, 'Plan Enfermedades Metabólicas', 30000, 2, 60000),
(4, 3, 'Plan Nutrición Deportiva', 28000, 3, 84000),
(5, 1, 'Plan Control de Peso', 25000, 3, 75000);

-- ============================================================
--  Vistas para mostrar en phpMyAdmin (precios, clientes, ids y productos).
--  Son solo consultas guardadas: el backend no las usa ni las modifica.
-- ============================================================

-- Productos (planes) con su id y precio por sesión
CREATE VIEW vista_productos AS
SELECT id        AS id_producto,
       nombre    AS producto,
       precio    AS precio_sesion,
       duracion  AS duracion_min,
       modalidad,
       categoria
FROM planes;

-- Clientes (usuarios con rol USER)
CREATE VIEW vista_clientes AS
SELECT id                             AS id_cliente,
       CONCAT(nombre, ' ', apellido)  AS cliente,
       correo,
       fono,
       especialidad,
       objetivo,
       fecha_registro
FROM usuarios
WHERE rol = 'USER';

-- Ventas: qué cliente reservó qué producto, a qué precio y cuánto pagó
CREATE VIEW vista_ventas AS
SELECT r.id                               AS id_reserva,
       u.id                               AS id_cliente,
       CONCAT(u.nombre, ' ', u.apellido)  AS cliente,
       d.plan_id                          AS id_producto,
       d.nombre_plan                      AS producto,
       d.precio_sesion,
       d.sesiones,
       d.subtotal,
       r.total                            AS total_reserva,
       r.medio_pago,
       r.estado,
       r.fecha
FROM reservas r
JOIN usuarios u         ON u.id = r.usuario_id
JOIN detalles_reserva d ON d.reserva_id = r.id;

-- ============================================================
--  Consultas útiles para la defensa (pégalas en la pestaña SQL de phpMyAdmin)
-- ============================================================
-- SELECT * FROM vista_productos;
-- SELECT * FROM vista_clientes;
-- SELECT * FROM vista_ventas ORDER BY id_reserva DESC;   -- aparece la reserva hecha desde React
-- SELECT id, nombre, correo, rol, LEFT(contrasena, 20) AS hash_bcrypt FROM usuarios;
-- SELECT t.token, u.correo, t.expiracion FROM refresh_tokens t JOIN usuarios u ON u.id = t.usuario_id;

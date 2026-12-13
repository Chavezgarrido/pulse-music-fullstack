-- =====================================================================
--  PULSE MUSIC - Base de datos MySQL (8.x)
--  Proyecto: Desarrollo Fullstack II - Evaluación Parcial 2
--
--  Cómo ejecutarlo (ver también las instrucciones en el chat):
--    mysql -u root -p < pulse_music.sql
--  o abrir este archivo en MySQL Workbench y presionar el rayo ⚡.
-- =====================================================================

DROP DATABASE IF EXISTS pulse_music;
CREATE DATABASE pulse_music
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE pulse_music;

-- ---------------------------------------------------------------------
-- 1) USUARIOS
--    Reemplaza lo que hoy se guarda en localStorage ("pulse_users").
--    IMPORTANTE: la contraseña NUNCA se guarda en texto plano; se guarda
--    el hash (por ejemplo con bcrypt, que genera el backend).
-- ---------------------------------------------------------------------
CREATE TABLE usuarios (
  id             INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  nombre         VARCHAR(100)  NOT NULL,
  email          VARCHAR(150)  NOT NULL,
  password_hash  VARCHAR(255)  NOT NULL,
  rol            ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',  -- rol de acceso (ROLE_USER / ROLE_ADMIN)
  creado_en      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_usuarios_email (email)   -- no se puede repetir el correo
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2) PLANES
--    Los dos planes de la página Profile: Pulse Free y Pulse Premium.
-- ---------------------------------------------------------------------
CREATE TABLE planes (
  id           TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre       VARCHAR(50)      NOT NULL,
  precio_clp   INT UNSIGNED     NOT NULL DEFAULT 0,   -- precio mensual en pesos chilenos
  descripcion  VARCHAR(255)     NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_planes_nombre (nombre)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3) SUSCRIPCIONES
--    Reemplaza "pulse_premium" de localStorage. Un usuario puede tener
--    varias a lo largo del tiempo (se suscribe, cancela, vuelve...),
--    pero la que cuenta es la que está en estado 'activa'.
-- ---------------------------------------------------------------------
CREATE TABLE suscripciones (
  id                    INT UNSIGNED NOT NULL AUTO_INCREMENT,
  usuario_id            INT UNSIGNED NOT NULL,
  plan_id               TINYINT UNSIGNED NOT NULL,
  estado                ENUM('activa','cancelada') NOT NULL DEFAULT 'activa',
  renovacion_automatica BOOLEAN      NOT NULL DEFAULT TRUE,
  fecha_inicio          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fecha_fin             DATETIME     NULL,           -- se llena al cancelar
  PRIMARY KEY (id),
  KEY idx_susc_usuario (usuario_id),
  CONSTRAINT fk_susc_usuario FOREIGN KEY (usuario_id)
    REFERENCES usuarios (id) ON DELETE CASCADE,
  CONSTRAINT fk_susc_plan FOREIGN KEY (plan_id)
    REFERENCES planes (id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 4) PAGOS
--    Cada cobro de la "Pasarela de Pago" de Profile.
--    No se guarda el número completo de la tarjeta (ni el CVV): eso es
--    una mala práctica de seguridad. Solo los últimos 4 dígitos.
-- ---------------------------------------------------------------------
CREATE TABLE pagos (
  id               INT UNSIGNED NOT NULL AUTO_INCREMENT,
  suscripcion_id   INT UNSIGNED NOT NULL,
  monto_clp        INT UNSIGNED NOT NULL,
  metodo           ENUM('tarjeta','mercado_pago_paypal') NOT NULL DEFAULT 'tarjeta',
  ultimos4         CHAR(4)      NULL,
  estado           ENUM('aprobado','rechazado') NOT NULL DEFAULT 'aprobado',
  pagado_en        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_pagos_susc FOREIGN KEY (suscripcion_id)
    REFERENCES suscripciones (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 5) CANCIONES
--    Las canciones vienen de la API de iTunes (itunesApi.js), así que
--    solo guardamos las que a alguien le dan "me gusta".
--    El id es el mismo trackId de iTunes (por eso no es AUTO_INCREMENT).
--    Los nombres de columna salen del mapTrack() del proyecto.
-- ---------------------------------------------------------------------
CREATE TABLE canciones (
  id                  BIGINT UNSIGNED NOT NULL,          -- trackId de iTunes
  titulo              VARCHAR(255)    NOT NULL,
  artista             VARCHAR(255)    NOT NULL,
  album               VARCHAR(255)    NULL,
  caratula            VARCHAR(500)    NULL,              -- imagen 600x600
  caratula_mini       VARCHAR(500)    NULL,              -- imagen 100x100
  audio_preview_url   VARCHAR(500)    NOT NULL,          -- previewUrl de iTunes
  duracion_segundos   INT UNSIGNED    NOT NULL DEFAULT 210,
  PRIMARY KEY (id),
  KEY idx_canciones_artista (artista)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 6) ME_GUSTA  ("Tus Me Gusta" de Library)
--    Tabla intermedia: un usuario puede dar like a muchas canciones y
--    una canción puede gustarle a muchos usuarios (relación N a N).
--    La llave primaria doble evita dar like dos veces a la misma canción.
-- ---------------------------------------------------------------------
CREATE TABLE me_gusta (
  usuario_id   INT UNSIGNED    NOT NULL,
  cancion_id   BIGINT UNSIGNED NOT NULL,
  creado_en    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (usuario_id, cancion_id),
  CONSTRAINT fk_mg_usuario FOREIGN KEY (usuario_id)
    REFERENCES usuarios (id) ON DELETE CASCADE,
  CONSTRAINT fk_mg_cancion FOREIGN KEY (cancion_id)
    REFERENCES canciones (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
--  DATOS DE EJEMPLO
-- =====================================================================

INSERT INTO planes (nombre, precio_clp, descripcion) VALUES
  ('Pulse Free',    0,    'Música con anuncios, 128 kbps, 6 saltos por hora'),
  ('Pulse Premium', 4990, 'Sin anuncios, audio Lossless, descargas offline, saltos infinitos');

-- OJO: estos hashes son solo de relleno para la demo (no son de bcrypt reales).
-- En el sistema real los genera el backend al registrar al usuario.
INSERT INTO usuarios (nombre, email, password_hash) VALUES
  ('Cristóbal Gatica', 'cristobal@ejemplo.cl', '$2b$10$HASH_DE_EJEMPLO_CRISTOBAL'),
  ('Felipe Chávez',    'felipe@ejemplo.cl',    '$2b$10$HASH_DE_EJEMPLO_FELIPE'),
  ('Humberto Ramírez', 'humberto@ejemplo.cl',  '$2b$10$HASH_DE_EJEMPLO_HUMBERTO');

-- Administrador de demostración (hash bcrypt real). Correo: admin@pulse.cl / Contraseña: Admin123!
-- Cambiar esta contraseña si el sistema se usa fuera de la demo.
INSERT INTO usuarios (nombre, email, password_hash, rol) VALUES
  ('Administrador Pulse', 'admin@pulse.cl', '$2a$10$4Dyx5huLdbWhJ.40XpazseO2FLI/nYUE.Z7LqgYPC7uewW9TypkWm', 'ADMIN');

-- Cristóbal es Premium, Felipe es Free, Humberto se suscribió y canceló.
INSERT INTO suscripciones (usuario_id, plan_id, estado, renovacion_automatica, fecha_inicio, fecha_fin) VALUES
  (1, 2, 'activa',    TRUE,  '2026-09-01 10:00:00', NULL),
  (2, 1, 'activa',    FALSE, '2026-03-10 09:30:00', NULL),
  (3, 2, 'cancelada', FALSE, '2026-07-05 18:20:00', '2026-08-05 18:20:00');

INSERT INTO pagos (suscripcion_id, monto_clp, metodo, ultimos4, estado, pagado_en) VALUES
  (1, 4990, 'tarjeta',             '4410', 'aprobado', '2026-09-01 10:00:00'),
  (1, 4990, 'tarjeta',             '4410', 'aprobado', '2026-10-01 10:00:00'),
  (3, 4990, 'mercado_pago_paypal', NULL,   'aprobado', '2026-07-05 18:20:00');

-- Canciones de ejemplo (los ids y URLs son ficticios, solo para probar).
INSERT INTO canciones (id, titulo, artista, album, caratula, caratula_mini, audio_preview_url, duracion_segundos) VALUES
  (1000001, 'Canción de prueba 1', 'Artista Demo A', 'Álbum Demo 1',
            'https://ejemplo.com/img/600x600bb-1.jpg', 'https://ejemplo.com/img/100x100bb-1.jpg',
            'https://ejemplo.com/audio/1.m4a', 215),
  (1000002, 'Canción de prueba 2', 'Artista Demo B', 'Álbum Demo 2',
            'https://ejemplo.com/img/600x600bb-2.jpg', 'https://ejemplo.com/img/100x100bb-2.jpg',
            'https://ejemplo.com/audio/2.m4a', 198),
  (1000003, 'Canción de prueba 3', 'Artista Demo A', 'Álbum Demo 1',
            'https://ejemplo.com/img/600x600bb-3.jpg', 'https://ejemplo.com/img/100x100bb-3.jpg',
            'https://ejemplo.com/audio/3.m4a', 243);

INSERT INTO me_gusta (usuario_id, cancion_id) VALUES
  (1, 1000001),
  (1, 1000002),
  (2, 1000001),
  (3, 1000003);

-- =====================================================================
--  CONSULTAS ÚTILES (para probar y para mostrar en la presentación)
--  Selecciona una y ejecútala por separado.
-- =====================================================================

-- A) "Tus Me Gusta" de un usuario (equivale a la página Library):
-- SELECT c.id, c.titulo, c.artista, c.album, c.duracion_segundos
-- FROM me_gusta mg
-- JOIN canciones c ON c.id = mg.cancion_id
-- WHERE mg.usuario_id = 1
-- ORDER BY mg.creado_en;

-- B) ¿Es Premium este usuario? (equivale a isPremium en AuthContext):
-- SELECT COUNT(*) > 0 AS es_premium
-- FROM suscripciones s
-- JOIN planes p ON p.id = s.plan_id
-- WHERE s.usuario_id = 1 AND s.estado = 'activa' AND p.nombre = 'Pulse Premium';

-- C) Login: buscar al usuario por correo (el backend compara el hash):
-- SELECT id, nombre, email, password_hash FROM usuarios WHERE email = 'cristobal@ejemplo.cl';

-- D) Dar "me gusta" / quitar "me gusta" (equivale a toggleLike):
-- INSERT IGNORE INTO me_gusta (usuario_id, cancion_id) VALUES (2, 1000002);
-- DELETE FROM me_gusta WHERE usuario_id = 2 AND cancion_id = 1000002;

-- E) Cancelar la suscripción Premium (equivale a setPremiumStatus(false)):
-- UPDATE suscripciones
-- SET estado = 'cancelada', renovacion_automatica = FALSE, fecha_fin = NOW()
-- WHERE usuario_id = 1 AND estado = 'activa';

-- F) Canciones más queridas por los usuarios:
-- SELECT c.titulo, c.artista, COUNT(*) AS total_likes
-- FROM me_gusta mg
-- JOIN canciones c ON c.id = mg.cancion_id
-- GROUP BY c.id, c.titulo, c.artista
-- ORDER BY total_likes DESC;

-- G) Ingresos totales por pagos aprobados:
-- SELECT SUM(monto_clp) AS total_clp FROM pagos WHERE estado = 'aprobado';

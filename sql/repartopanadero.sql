-- RepartoPanadero — esquema de la base de datos (MySQL, base `uclm`)
-- Aplicar con:  mysql -u root -p uclm < sql/repartopanadero.sql
-- (la contraseña por defecto configurada en Persistencia.AgenteBD es 1234)

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS uclm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE uclm;

-- ---------------------------------------------------------------------------
-- usuario (ya existente): credenciales
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
  login varchar(30) NOT NULL PRIMARY KEY,
  pass  varchar(30) DEFAULT NULL,
  rol   varchar(30) DEFAULT NULL       -- tipo de usuario: usuario|panadero|obrador|dependiente|propietario|cliente
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------------
-- cliente: datos de contacto del cliente
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cliente (
  id           INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nombre       varchar(100) NOT NULL,
  telefono     varchar(30)  DEFAULT NULL,
  email        varchar(100) DEFAULT NULL,
  lugarEntrega varchar(200) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------------
-- producto: catálogo de la panadería
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS producto (
  id             varchar(30) NOT NULL PRIMARY KEY,
  nombre         varchar(100) NOT NULL,
  descripcion    varchar(255) DEFAULT NULL,
  disponibilidad TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------------
-- pedido: encargos. estado ∈ EstadoPedido
-- (recibido, confirmado, enPreparacion, listo, enviado, entregado, cancelado, rechazado)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pedido (
  referencia   varchar(40) NOT NULL PRIMARY KEY,
  fechaSol     DATETIME    NOT NULL,
  fechaEntrega DATETIME    DEFAULT NULL,
  lugarEntrega varchar(200) DEFAULT NULL,
  alergenos    varchar(255) DEFAULT NULL,
  notas        varchar(255) DEFAULT NULL,
  estado       varchar(20) NOT NULL,
  cliente      varchar(100) DEFAULT NULL,
  telefono     varchar(30)  DEFAULT NULL,
  email        varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------------
-- detalle_pedido: líneas de un pedido (DetallesPedido)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS detalle_pedido (
  id            INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  referencia    varchar(40) NOT NULL,
  producto      varchar(30) DEFAULT NULL,
  cantidad      INT NOT NULL DEFAULT 1,
  observaciones varchar(255) DEFAULT NULL,
  CONSTRAINT fk_detalle_pedido   FOREIGN KEY (referencia) REFERENCES pedido (referencia) ON DELETE CASCADE,
  CONSTRAINT fk_detalle_producto FOREIGN KEY (producto)   REFERENCES producto (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------------
-- Datos iniciales: catálogo de ejemplo
-- ---------------------------------------------------------------------------
INSERT INTO producto (id, nombre, descripcion, disponibilidad) VALUES
  ('PAN-BARRA',   'Barra de pan',      'Pan de trigo, barra de 250 g', 1),
  ('PAN-MOLDE',   'Pan de molde',      'Pan de molde de trigo, 500 g', 1),
  ('PAN-INTEGRAL','Pan integral',      'Pan de cereales integrales',   1),
  ('CROISSANT',   'Croissant',         'Croissant de mantequilla',     1),
  ('MAGDALENA',   'Magdalena',         'Magdalena casera',             1),
  ('BOLLERIA',    'Bollería variada',  'Surtido de bollería del día',  1),
  ('ENSAYMADA',   'Ensaimada',         'Ensaimada con azúcar',         1),
  ('TARTA',       'Tarta del día',     'Tarta artesanal del día',      1)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

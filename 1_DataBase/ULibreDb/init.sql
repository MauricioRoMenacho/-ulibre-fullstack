-- ==============================================================================
-- ULibre - init.sql
-- Esquema relacional + datos iniciales de demostracion.
-- Motor: PostgreSQL 18. Base: Anexo A (EP01-EP04) y Especificaciones Cap. 5 (Diagrama 16).
-- Estructura inspirada en NexusMonolitico (Henry Wong) - solo referencia tecnica.
-- Uso academico. Prohibido uso comercial o de produccion (Apache-2.0).
-- ==============================================================================

-- 1. EXTENSIONES ---------------------------------------------------------------
-- citext: busquedas de texto insensibles a mayusculas/minusculas (nombre, carne, placa).
CREATE EXTENSION IF NOT EXISTS citext;

-- 2. ESTRUCTURA (TABLAS) -------------------------------------------------------

-- zona_estacionamiento: aforo por zona. espacios_disponibles y estado
-- Disponible/No disponible son DERIVADOS (no se almacenan).
CREATE TABLE zona_estacionamiento (
    id_zona          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre           CITEXT      NOT NULL UNIQUE,
    capacidad_total  INT         NOT NULL CHECK (capacidad_total > 0),
    ocupacion_actual INT         NOT NULL DEFAULT 0 CHECK (ocupacion_actual >= 0),
    estado           VARCHAR(10) NOT NULL DEFAULT 'activo' CHECK (estado IN ('activo','inactivo')),
    CONSTRAINT chk_aforo CHECK (ocupacion_actual <= capacidad_total)
);
CREATE INDEX idx_zona_activa ON zona_estacionamiento(estado) WHERE estado = 'activo';

-- usuario_prueba: base de prueba de alumnos. Vigente si fecha_vigencia >= CURRENT_DATE.
CREATE TABLE usuario_prueba (
    id_usuario      INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carne           CITEXT       NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    fecha_vigencia  DATE         NOT NULL,
    estado          VARCHAR(10)  NOT NULL DEFAULT 'activo' CHECK (estado IN ('activo','inactivo'))
);

-- vehiculo_autorizado: vehiculos por usuario. Inactivo = no autorizado.
CREATE TABLE vehiculo_autorizado (
    id_vehiculo  INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_usuario   INT         NOT NULL,
    placa        CITEXT      NOT NULL,
    marca_modelo VARCHAR(80),
    estado       VARCHAR(10) NOT NULL DEFAULT 'activo' CHECK (estado IN ('activo','inactivo')),
    CONSTRAINT fk_vehiculo_usuario FOREIGN KEY (id_usuario) REFERENCES usuario_prueba(id_usuario),
    CONSTRAINT uq_vehiculo_placa UNIQUE (id_usuario, placa)
);
CREATE INDEX idx_vehiculo_usuario ON vehiculo_autorizado(id_usuario);

-- movimiento_vehicular: nucleo transaccional (ingreso/salida).
CREATE TABLE movimiento_vehicular (
    id_movimiento   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_zona         INT        NOT NULL,
    id_usuario      INT        NOT NULL,
    id_vehiculo     INT        NOT NULL,
    tipo_movimiento VARCHAR(7) NOT NULL CHECK (tipo_movimiento IN ('INGRESO','SALIDA')),
    fecha_hora      TIMESTAMP  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mov_zona     FOREIGN KEY (id_zona)     REFERENCES zona_estacionamiento(id_zona),
    CONSTRAINT fk_mov_usuario  FOREIGN KEY (id_usuario)  REFERENCES usuario_prueba(id_usuario),
    CONSTRAINT fk_mov_vehiculo FOREIGN KEY (id_vehiculo) REFERENCES vehiculo_autorizado(id_vehiculo)
);
CREATE INDEX idx_mov_zona  ON movimiento_vehicular(id_zona);
CREATE INDEX idx_mov_fecha ON movimiento_vehicular(fecha_hora);
CREATE INDEX idx_mov_tipo  ON movimiento_vehicular(tipo_movimiento);

-- 3. DATOS INICIALES (SEED) ----------------------------------------------------

-- Zonas de demostracion (capacidad total 280, ocupacion 225, libres 55).
INSERT INTO zona_estacionamiento (nombre, capacidad_total, ocupacion_actual, estado) VALUES
  ('S1', 120, 94, 'activo'),   -- libres 26  -> Disponible
  ('S2',  90, 90, 'activo'),   -- libres 0   -> No disponible
  ('S3',  70, 41, 'activo');   -- libres 29  -> Disponible

-- Usuarios de prueba (cubren los 4 escenarios de HU-04).
INSERT INTO usuario_prueba (carne, nombre_completo, fecha_vigencia, estado) VALUES
  ('20235131', 'Mauricio Ariel Rodriguez Menacho', DATE '2027-12-31', 'activo'),  -- vigente
  ('20234862', 'Sebastian Fernando Narvaez Caceres', DATE '2027-12-31', 'activo'),-- vigente (2do alumno)
  ('20201848', 'Samanta Leonor Rojas Toro', DATE '2024-03-31', 'activo'),         -- carne NO vigente
  ('20080493', 'Juan Carlos Huarcaya Huamantalla', DATE '2027-12-31', 'inactivo');-- usuario inactivo

-- Vehiculos autorizados.
INSERT INTO vehiculo_autorizado (id_usuario, placa, marca_modelo, estado) VALUES
  (1, 'ABC-123', 'Toyota Yaris', 'activo'),   -- autorizado (caso aprobado)
  (1, 'XYZ-789', 'Kia Rio',      'inactivo'), -- vehiculo NO autorizado (desactivado)
  (2, 'DEF-456', 'Nissan Versa', 'activo'),   -- autorizado
  (3, 'GHI-012', 'Suzuki Swift', 'activo');   -- del usuario con carne no vigente

-- Movimientos semilla (para historial y reportes del Release 02).
-- Nota: la ocupacion_actual de las zonas se sembro directamente arriba (demo);
-- estos movimientos existen para poblar el historial y el ranking de demanda.
INSERT INTO movimiento_vehicular (id_zona, id_usuario, id_vehiculo, tipo_movimiento, fecha_hora) VALUES
  (1, 1, 1, 'INGRESO', TIMESTAMP '2026-07-15 08:12:00'),
  (1, 1, 1, 'SALIDA',  TIMESTAMP '2026-07-15 12:40:00'),
  (1, 2, 3, 'INGRESO', TIMESTAMP '2026-07-15 09:05:00'),
  (3, 2, 3, 'INGRESO', TIMESTAMP '2026-07-16 09:05:00'),
  (2, 2, 3, 'INGRESO', TIMESTAMP '2026-07-16 10:20:00'),
  (1, 1, 1, 'INGRESO', TIMESTAMP '2026-07-16 11:00:00'),
  (1, 2, 3, 'SALIDA',  TIMESTAMP '2026-07-16 13:15:00');

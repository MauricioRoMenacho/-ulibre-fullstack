# 03 · Modelo de datos propuesto

**Fuente:** Especificaciones Cap. 5 · Diagrama 16 (Figura 5.16) + reglas de negocio del Anexo A (EP01, EP02) + datos de demostración de las instrucciones.
**Motor:** PostgreSQL 18. **Acceso:** JDBC. **4 tablas** + 1 vista opcional. **Nombres en singular y `snake_case`.**

> Regla estructural: `espacios_disponibles` y el estado `Disponible / No disponible` **no se almacenan**: son **derivados** de `capacidad_total` y `ocupacion_actual`.

---

## 1. Diagrama relacional (cardinalidades)

```
usuario_prueba (1) ───< (N) vehiculo_autorizado
usuario_prueba (1) ───< (N) movimiento_vehicular
vehiculo_autorizado (1) ───< (N) movimiento_vehicular
zona_estacionamiento (1) ───< (N) movimiento_vehicular
```

`movimiento_vehicular` es el núcleo transaccional: converge las 3 FK (zona, usuario, vehículo).

---

## 2. Tablas

### 2.1 `zona_estacionamiento`

| Columna | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id_zona` | `INT GENERATED ALWAYS AS IDENTITY` | **PK** | Identificador |
| `nombre` | `CITEXT` | **UNIQUE**, `NOT NULL` | Nombre único (case-insensitive, p. ej. S1) |
| `capacidad_total` | `INT` | `NOT NULL`, `CHECK (capacidad_total > 0)` | Aforo máximo |
| `ocupacion_actual` | `INT` | `NOT NULL`, `DEFAULT 0`, `CHECK (ocupacion_actual >= 0)` | Ocupados actuales |
| `estado` | `VARCHAR(10)` | `NOT NULL`, `DEFAULT 'activo'`, `CHECK (estado IN ('activo','inactivo'))` | Activa/desactivada |
| — | — | `CONSTRAINT chk_aforo CHECK (ocupacion_actual <= capacidad_total)` | **Regla 0 ≤ ocupación ≤ capacidad** |

**Derivados (calculados en el Service, no columnas):** `espacios_disponibles = capacidad_total - ocupacion_actual`; `estado_disponibilidad = 'Disponible' si espacios_disponibles > 0, si no 'No disponible'`.

**Índices:** PK (implícito) + `UNIQUE(nombre)`; índice parcial `idx_zona_activa ON zona_estacionamiento(estado) WHERE estado = 'activo'` para la consulta pública.

### 2.2 `usuario_prueba`

| Columna | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id_usuario` | `INT GENERATED ALWAYS AS IDENTITY` | **PK** | Identificador |
| `carne` | `CITEXT` | **UNIQUE**, `NOT NULL` | Carné universitario (único) |
| `nombre_completo` | `VARCHAR(120)` | `NOT NULL` | Nombre del alumno |
| `fecha_vigencia` | `DATE` | `NOT NULL` | Vigencia del carné; **vigente si `fecha_vigencia >= CURRENT_DATE`** |
| `estado` | `VARCHAR(10)` | `NOT NULL`, `DEFAULT 'activo'`, `CHECK (estado IN ('activo','inactivo'))` | Activo/desactivado |

**Regla:** un usuario **inactivo** o con **carné no vigente** no pasa la validación de acceso (HU-04). *Decisión D-03 (doc 08): la vigencia se modela como fecha para hacer el escenario "carné no vigente" data-driven y testeable.*

**Índices:** PK + `UNIQUE(carne)`.

### 2.3 `vehiculo_autorizado`

| Columna | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id_vehiculo` | `INT GENERATED ALWAYS AS IDENTITY` | **PK** | Identificador |
| `id_usuario` | `INT` | `NOT NULL`, **FK → usuario_prueba(id_usuario)** | Dueño (1 vehículo ↔ 1 usuario) |
| `placa` | `CITEXT` | `NOT NULL` | Placa presentada |
| `marca_modelo` | `VARCHAR(80)` | `NULL` | Opcional (D-04) |
| `estado` | `VARCHAR(10)` | `NOT NULL`, `DEFAULT 'activo'`, `CHECK (estado IN ('activo','inactivo'))` | Autorizado/no |
| — | — | `UNIQUE(id_usuario, placa)` | Sin placa duplicada por usuario |

**Regla:** un vehículo **inactivo** no es autorizado; la placa presentada debe coincidir con un vehículo autorizado y activo del usuario validado.

**Índices:** PK + FK `id_usuario` + `UNIQUE(id_usuario, placa)`.

### 2.4 `movimiento_vehicular`

| Columna | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id_movimiento` | `INT GENERATED ALWAYS AS IDENTITY` | **PK** | Identificador |
| `id_zona` | `INT` | `NOT NULL`, **FK → zona_estacionamiento** | Zona del movimiento |
| `id_usuario` | `INT` | `NOT NULL`, **FK → usuario_prueba** | Usuario |
| `id_vehiculo` | `INT` | `NOT NULL`, **FK → vehiculo_autorizado** | Vehículo |
| `tipo_movimiento` | `VARCHAR(7)` | `NOT NULL`, `CHECK (tipo_movimiento IN ('INGRESO','SALIDA'))` | Tipo |
| `fecha_hora` | `TIMESTAMP` | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP` | Marca de tiempo |

**Reglas:** un `INGRESO` solo se inserta con validación aprobada y `espacios_disponibles > 0`; una `SALIDA` solo con `ocupacion_actual > 0`. El INSERT del movimiento y el UPDATE de `ocupacion_actual` ocurren **en la misma transacción** (ver doc 04 y doc 06).

**Índices:** PK + FKs; `idx_mov_zona(id_zona)`, `idx_mov_fecha(fecha_hora)`, `idx_mov_tipo(tipo_movimiento)` para los filtros del historial (HU-12) y reportes (HU-13).

### 2.5 `vista_reporte_ocupacion` (opcional)

Vista derivada (no tabla) para HU-13: agrega `movimiento_vehicular` por zona (conteo de INGRESO, conteo de SALIDA, total). Se marca `<<vista>>`. *Decisión D-05: puede implementarse como vista SQL o resolverse por consulta agregada en `ReporteService`. Recomendado: consulta agregada parametrizada por rango de fechas (la vista no acepta el filtro de periodo con la misma flexibilidad).*

---

## 3. DDL propuesto (extracto de `init.sql`)

```sql
CREATE EXTENSION IF NOT EXISTS citext;

CREATE TABLE zona_estacionamiento (
    id_zona          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre           CITEXT      NOT NULL UNIQUE,
    capacidad_total  INT         NOT NULL CHECK (capacidad_total > 0),
    ocupacion_actual INT         NOT NULL DEFAULT 0 CHECK (ocupacion_actual >= 0),
    estado           VARCHAR(10) NOT NULL DEFAULT 'activo' CHECK (estado IN ('activo','inactivo')),
    CONSTRAINT chk_aforo CHECK (ocupacion_actual <= capacidad_total)
);
CREATE INDEX idx_zona_activa ON zona_estacionamiento(estado) WHERE estado = 'activo';

CREATE TABLE usuario_prueba (
    id_usuario      INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carne           CITEXT      NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    fecha_vigencia  DATE        NOT NULL,
    estado          VARCHAR(10) NOT NULL DEFAULT 'activo' CHECK (estado IN ('activo','inactivo'))
);

CREATE TABLE vehiculo_autorizado (
    id_vehiculo  INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_usuario   INT         NOT NULL,
    placa        CITEXT      NOT NULL,
    marca_modelo VARCHAR(80),
    estado       VARCHAR(10) NOT NULL DEFAULT 'activo' CHECK (estado IN ('activo','inactivo')),
    CONSTRAINT fk_vehiculo_usuario FOREIGN KEY (id_usuario) REFERENCES usuario_prueba(id_usuario),
    CONSTRAINT uq_vehiculo_placa UNIQUE (id_usuario, placa)
);

CREATE TABLE movimiento_vehicular (
    id_movimiento   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_zona         INT         NOT NULL,
    id_usuario      INT         NOT NULL,
    id_vehiculo     INT         NOT NULL,
    tipo_movimiento VARCHAR(7)  NOT NULL CHECK (tipo_movimiento IN ('INGRESO','SALIDA')),
    fecha_hora      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mov_zona     FOREIGN KEY (id_zona)     REFERENCES zona_estacionamiento(id_zona),
    CONSTRAINT fk_mov_usuario  FOREIGN KEY (id_usuario)  REFERENCES usuario_prueba(id_usuario),
    CONSTRAINT fk_mov_vehiculo FOREIGN KEY (id_vehiculo) REFERENCES vehiculo_autorizado(id_vehiculo)
);
CREATE INDEX idx_mov_zona  ON movimiento_vehicular(id_zona);
CREATE INDEX idx_mov_fecha ON movimiento_vehicular(fecha_hora);
CREATE INDEX idx_mov_tipo  ON movimiento_vehicular(tipo_movimiento);
```

---

## 4. Datos iniciales de demostración (seed)

### 4.1 Zonas (exigidas por las instrucciones)

| Nombre | capacidad_total | ocupacion_actual | espacios_disponibles (derivado) | estado_disponibilidad (derivado) |
|---|---|---|---|---|
| S1 | 120 | 94 | 26 | Disponible |
| S2 | 90 | 90 | 0 | **No disponible** |
| S3 | 70 | 41 | 29 | Disponible |
| **Totales** | **280** | **225** | **55** | — |

```sql
INSERT INTO zona_estacionamiento (nombre, capacidad_total, ocupacion_actual, estado) VALUES
  ('S1', 120, 94, 'activo'),
  ('S2',  90, 90, 'activo'),
  ('S3',  70, 41, 'activo');
```

> **Nota de coherencia (D-06):** la `ocupacion_actual` inicial se **siembra directamente** para reproducir el estado de demostración (S1=94, S2=90, S3=41). No se deriva de los movimientos semilla. Los movimientos semilla del punto 4.3 existen para poblar el **historial y los reportes** (HU-11 a HU-13), no para reconstruir el aforo total. Esto se documenta como simplificación de demo.

### 4.2 Usuarios y vehículos (coherentes con los escenarios de HU-04)

| carne | nombre_completo | fecha_vigencia | estado | Escenario que habilita |
|---|---|---|---|---|
| `20235131` | Mauricio Rodríguez | 2027-12-31 | activo | Carné vigente (caso aprobado) |
| `20234862` | Sebastián Narváez | 2027-12-31 | activo | Segundo alumno vigente (reemplaza el caso "Docente") |
| `20201848` | Samanta Rojas | 2024-03-31 | activo | **Carné no vigente** (fecha pasada) |
| `20080493` | Juan Huarcaya | 2027-12-31 | inactivo | Usuario desactivado |
| *(no existe)* `99999999` | — | — | — | **Carné no registrado** |

| id_usuario (dueño) | placa | marca_modelo | estado | Escenario |
|---|---|---|---|---|
| 20235131 | `ABC-123` | Toyota Yaris | activo | Vehículo autorizado (aprobado) |
| 20235131 | `XYZ-789` | Kia Rio | inactivo | Vehículo no autorizado (desactivado) |
| 20234862 | `DEF-456` | Nissan Versa | activo | Autorizado |
| *(placa presentada no registrada)* | `NOP-000` | — | — | **Vehículo no coincide** |

> Los IDs reales serán autogenerados; el seed referencia por `carne`. Estos datos cubren los 4 resultados de HU-04: aprobado, carné no vigente, carné no registrado, vehículo no autorizado.

### 4.3 Movimientos semilla (para historial y reportes de R02)

Un conjunto pequeño de `movimiento_vehicular` (INGRESO/SALIDA en distintas zonas y fechas) para que HU-11/12/13 tengan datos. Ejemplo mínimo:

| id_zona | usuario | vehículo | tipo | fecha_hora |
|---|---|---|---|---|
| S1 | 20235131 | ABC-123 | INGRESO | 2026-07-15 08:12 |
| S1 | 20235131 | ABC-123 | SALIDA  | 2026-07-15 12:40 |
| S3 | 20234862 | DEF-456 | INGRESO | 2026-07-16 09:05 |
| S2 | 20234862 | DEF-456 | INGRESO | 2026-07-16 10:20 |

Cantidad y distribución finales a ajustar en implementación para que el **ranking de demanda** (HU-13) sea demostrable (una zona con más movimientos que otra).

---

## 5. Trazabilidad tabla ↔ regla de negocio

| Tabla | Reglas soportadas | HU |
|---|---|---|
| `zona_estacionamiento` | nombre único; `capacidad_total > 0`; `0 ≤ ocupacion_actual ≤ capacidad_total`; estado activo/inactivo; derivación de disponibilidad | HU-01, HU-02, HU-03 |
| `usuario_prueba` | carné único; vigencia; inactivo no autorizado | HU-04, HU-07–HU-10 |
| `vehiculo_autorizado` | pertenece a un usuario; inactivo no autorizado; placa coincidente | HU-04, HU-07–HU-10 |
| `movimiento_vehicular` | ingreso requiere validación + espacios; salida requiere ocupación > 0; transacción con aforo | HU-05, HU-06, HU-11–HU-13 |

**Restricción de alcance:** solo estas 4 tablas (+ vista opcional). No se crean tablas de pagos, reservas, espacios individuales, sensores, roles ni contraseñas.

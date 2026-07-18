# 06 · Plan de implementación

**Modalidad (instrucciones nuevas):** sin GitHub. Todo el código nuevo dentro de la carpeta local `ULibre-FullStack/`. Al cerrar cada bloque se genera un **ZIP descargable** del proyecto. NexusMonolitico-main (zip) es referencia de solo lectura y no se modifica.
**Orden general:** el orden sigue el Release/Sprint Backlog del Anexo A: BD → EP01 (zonas + disponibilidad) → EP02 (validación → movimientos/aforo) → integración → EP03 → EP04.

---

## 1. Orden exacto por bloques

### Bloque 0 — Andamiaje e infraestructura
1. Crear estructura `ULibre-FullStack/` (árbol del doc 02).
2. `4_Infraestructure/docker-compose.yml` (postgres:18 + backend temurin 21 + nginx) adaptado.
3. `1_DataBase/ULibreDb/{docker-compose.yml,init.sql}` con **solo** `zona_estacionamiento` al inicio (las demás tablas se agregan en sus bloques) o el esquema completo desde ya (recomendado: esquema completo + seed por bloques).
4. Backend base: `pom.xml`, `App.java`, `config/*` (con `ConexionDB` por petición), `util/*`, `exception/*`, `CrudRepository`.
5. `README.md` con atribución y pasos de ejecución. **→ ZIP `ULibre-FullStack_bloque0.zip`**

### Bloque 1 — EP01: Zonas + consulta pública (R01 · Sprint 1)
1. Tabla `zona_estacionamiento` + seed S1/S2/S3.
2. Backend: `Zona`, `ZonaDTO`, `ZonaRepository`, `ZonaService` (validaciones: nombre único, capacidad > 0, capacidad ≥ ocupación), `ZonaController` (`/zonas`).
3. Backend: `DisponibilidadService` + `DisponibilidadController` (`/disponibilidad`, cálculo derivado, solo activas).
4. Frontend: `DisponibilidadComponent` (F01), `ZonasComponent` (F02), `ZonaFormComponent` (F03) + servicios.
5. Pruebas unitarias de `ZonaService` (T-01, T-02, T-03, T-11). **→ ZIP `..._bloque1.zip`**

### Bloque 2 — EP02: Validación (R01 · Sprint 2)
1. Tablas `usuario_prueba` y `vehiculo_autorizado` + seed (escenarios HU-04).
2. Backend: entidades/DTO/repositorios de usuario y vehículo (lectura para validación).
3. Backend: `ValidacionService` (orden: carné registrado → vigente → vehículo autorizado) + `ValidacionController` (`/validaciones`).
4. Frontend: `ValidacionComponent` (F04 lectura, F05 aprobado, F06 rechazado) — stepper con bloqueo del paso 3.
5. Pruebas unitarias de `ValidacionService` (T-04, T-05, T-06). **→ ZIP `..._bloque2.zip`**

### Bloque 3 — EP02: Movimientos y aforo (R01 · Sprint 3)
1. Tabla `movimiento_vehicular`.
2. Backend: `Movimiento`, DTOs, `MovimientoRepository` (**transacción** INSERT movimiento + UPDATE ocupación), `MovimientoService` (depende de `ValidacionService`; reglas de aforo), `MovimientoController` (`POST /movimientos`).
3. Frontend: `MovimientoComponent` (F07) con estados de botones y recálculo visible.
4. Pruebas: `MovimientoService` (T-07, T-08, T-10) + aforo transaccional. **→ ZIP `..._bloque3.zip`**

### Bloque 4 — Integración y cierre del MVP (R01 · Sprint 4)
1. Prueba integrada del flujo zona → validación → movimiento → disponibilidad.
2. Colección + environment de **Postman** (recursos R01).
3. Corrección de bugs de interfaz; guion de demo.
4. Verificación de compilación sin errores y pruebas en verde. **→ ZIP `..._bloque4_R01.zip`** (Release 01 completo)

### Bloque 5 — EP03: Usuarios y vehículos (R02 · Sprints 1-2)
1. Backend CRUD `/usuarios` y `/vehiculos` (carné único, desactivación lógica, filtros).
2. Frontend: `UsuariosComponent` (F08), `UsuarioFormComponent` (F09).
3. Pruebas de CRUD y carné único. **→ ZIP `..._bloque5.zip`**

### Bloque 6 — EP04: Historial y reportes (R02 · Sprints 3-4)
1. Backend: `GET /movimientos` con filtros (zona, rango de fechas, tipo) + validación de rango; `ReporteService` + `GET /reportes/ocupacion` (por zona/periodo + ranking).
2. Frontend: `HistorialComponent` (F10), `OcupacionComponent` (F11).
3. Pruebas: rango inválido (T-09) y datos insuficientes (T-12); Postman R02. **→ ZIP `..._bloque6_R02.zip`** (proyecto completo)

> **Regla de cierre (DoD):** ningún bloque se declara terminado con errores de compilación o pruebas fallidas.

---

## 2. Transacciones críticas — Tarea 11

Todas usan el molde de `IngresoRepository.registrarIngresoCompleto()` de Nexus: una `Connection` (por petición), `setAutoCommit(false)`, operaciones, `commit()`, `rollback()` en `catch`, `close()` en `finally`.

### 2.1 Registrar ingreso (HU-05) — `MovimientoService.procesarIngreso` + `MovimientoRepository.registrarIngreso`
Precondiciones (en `Service`, antes de abrir la transacción de escritura):
1. `ValidacionService.validar(carne, placa).aprobado == true` → si no, `ReglaNegocioException` "Movimiento bloqueado: validación fallida".
2. Zona existe y activa; leer aforo. Si `espacios_disponibles == 0` → `ReglaNegocioException` "Zona No disponible".

Transacción (`Repository`, con `SELECT ... FOR UPDATE` sobre la fila de zona para evitar carreras):
```
BEGIN
  SELECT capacidad_total, ocupacion_actual FROM zona_estacionamiento WHERE id_zona = ? FOR UPDATE;
  -- re-chequeo: ocupacion_actual < capacidad_total
  INSERT INTO movimiento_vehicular (id_zona,id_usuario,id_vehiculo,tipo_movimiento,fecha_hora) VALUES (?,?,?, 'INGRESO', now());
  UPDATE zona_estacionamiento SET ocupacion_actual = ocupacion_actual + 1 WHERE id_zona = ?;
COMMIT   -- rollback ante cualquier fallo
```
Post: recalcular estado derivado y devolverlo.

### 2.2 Registrar salida (HU-06) — `MovimientoService.procesarSalida`
Precondición: leer aforo; si `ocupacion_actual == 0` → `ReglaNegocioException` "No hay ocupación para registrar una salida". (No requiere validación de carné, según Diagrama 14.)
Transacción:
```
BEGIN
  SELECT ocupacion_actual FROM zona_estacionamiento WHERE id_zona = ? FOR UPDATE;
  -- re-chequeo: ocupacion_actual > 0
  INSERT INTO movimiento_vehicular (..., tipo_movimiento) VALUES (..., 'SALIDA', now());
  UPDATE zona_estacionamiento SET ocupacion_actual = ocupacion_actual - 1 WHERE id_zona = ?;
COMMIT
```

### 2.3 Actualizar ocupación / registrar movimiento
No son transacciones separadas: **el registro del movimiento y la actualización de la ocupación son una única transacción** (requisito explícito de las instrucciones y del Anexo A). El invariante `0 ≤ ocupacion_actual ≤ capacidad_total` se garantiza por el `CHECK` de tabla + el `SELECT ... FOR UPDATE` + re-chequeo en la misma transacción; ante violación, `rollback` y error de negocio.

---

## 3. Plan de pruebas — Tareas 12 y 13

### 3.1 Niveles
- **Unitarias (JUnit 5 + Mockito):** servicios con repositorios mockeados (patrón `@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`). Cubren reglas de negocio.
- **Integración:** flujo backend real contra Postgres de prueba (zona → validación → movimiento → disponibilidad); verifica la transaccionalidad del aforo.
- **API / Postman:** colección con casos positivos y negativos por endpoint (incluye los mensajes literales).
- **Frontend:** validaciones de formularios, estados vacío/carga/error, deshabilitado de botones por aforo (Karma/Jasmine, incluidos en Angular).
- **Reglas de aforo:** pruebas específicas de límites (0 y capacidad).

### 3.2 Casos mínimos obligatorios (Tarea 13)

| ID | Caso | Regla / mensaje | Nivel | Servicio/endpoint |
|---|---|---|---|---|
| T-01 | Capacidad mayor que cero | "La capacidad total debe ser mayor que cero" | Unit | `ZonaService.registrar` |
| T-02 | Nombre de zona único | "Ya existe una zona con ese nombre" | Unit | `ZonaService.registrar` |
| T-03 | Capacidad no menor que ocupación actual | "La capacidad no puede ser menor que la ocupación actual" | Unit | `ZonaService.editar` |
| T-04 | Carné no registrado | motivo "Carné no registrado", `aprobado=false` | Unit | `ValidacionService` |
| T-05 | Carné no vigente | motivo "Carné no vigente" | Unit | `ValidacionService` |
| T-06 | Vehículo no autorizado | motivo "Vehículo no autorizado" | Unit | `ValidacionService` |
| T-07 | Ingreso bloqueado con zona llena | "Zona No disponible"; sin INSERT/UPDATE | Unit + Integración | `MovimientoService.procesarIngreso` |
| T-08 | Salida bloqueada con ocupación cero | "No hay ocupación para registrar una salida" | Unit + Integración | `MovimientoService.procesarSalida` |
| T-09 | Rango de fechas inválido | "Rango de fechas inválido" (inicio > fin) | Unit | `MovimientoService.historial` / `ReporteService` |
| T-10 | Actualización transaccional del aforo | INSERT movimiento + UPDATE ocupación atómicos; rollback ante fallo | Integración | `MovimientoRepository` |
| T-11 | Estado Disponible/No disponible | `>0` Disponible, `=0` No disponible | Unit | `DisponibilidadService` |
| T-12 | Datos insuficientes para reportes | "No hay datos suficientes para generar el reporte" | Unit + API | `ReporteService` |

Complementarias sugeridas: ingreso válido (feliz), salida válida, bloqueo por validación fallida (T-04/05/06 → ingreso), carné duplicado en registro de usuario (409), consulta pública no muestra zonas inactivas.

---

## 4. Definition of Done por incremento (del Informe)

Un incremento se considera terminado cuando: compila sin errores; persiste realmente en PostgreSQL; las validaciones están en backend; maneja códigos/errores HTTP correctamente; tiene pruebas unitarias de las reglas críticas en verde; y mantiene la trazabilidad épica → HU → pantalla → endpoint → servicio → repositorio → tabla → prueba (doc 07).

# 04 · Contrato de API propuesto

**Estilo:** REST/JSON sobre `com.sun.net.httpserver.HttpServer` (un `HttpContext` por recurso).
**Base URL:** `http://{host}:{puerto}/{context-path}` → propuesto `context-path = ULibreBE/api`.
Ejemplo local (fat JAR): `http://localhost:8080/ULibreBE/api`. Vía Docker: `http://localhost:9090/ULibreBE/api`.
**Serialización:** Gson. **Mensajes de error:** `{ "error": "…" }`. **Sin autenticación.**

**Códigos HTTP usados:** `200` OK · `201` Created · `204` No Content · `400` Bad Request (entrada malformada) · `404` Not Found (recurso inexistente) · `405` Method Not Allowed · `409` Conflict (integridad: duplicados/FK) · `422` Unprocessable Entity (regla de negocio: aforo/validación/rango) · `500` Internal Server Error.

> Los mensajes entre comillas son **literales del Anexo A / auditoría de mockups** y deben respetarse tal cual.

---

## 1. Recurso `zonas` (EP01 · HU-01, HU-02) — Administrador

| Método | Ruta | Objetivo | Request (body) | Response OK | Validaciones y errores | HU |
|---|---|---|---|---|---|---|
| GET | `/zonas` | Listar zonas (admin: nombre, capacidad, ocupación, estado) | — | `200` `[ZonaDTO]`; si vacío `[]` con mensaje UI "No hay zonas registradas" | — | HU-02 |
| GET | `/zonas/{id}` | Obtener una zona | — | `200` `ZonaDTO` | `404` "Zona no encontrada" | HU-01 |
| POST | `/zonas` | Registrar zona | `{ "nombre", "capacidadTotal" }` | `201` `ZonaDTO` (`ocupacionActual=0`, `estado=activo`) + msg "Zona registrada correctamente" | `422` "La capacidad total debe ser mayor que cero"; `409` "Ya existe una zona con ese nombre"; `400` body inválido | HU-01 |
| PUT | `/zonas/{id}` | Editar nombre/capacidad | `{ "nombre", "capacidadTotal" }` | `200` + msg "Zona actualizada correctamente" | `422` "La capacidad no puede ser menor que la ocupación actual"; `422` "La capacidad total debe ser mayor que cero"; `409` "Ya existe una zona con ese nombre"; `404` | HU-01 |
| DELETE | `/zonas/{id}` | **Desactivar** (lógico: `estado=inactivo`) | — | `200` + msg "Zona desactivada" (deja de listarse en consulta pública) | `404` | HU-01 |

`ZonaDTO`: `{ idZona, nombre, capacidadTotal, ocupacionActual, estado }`.

---

## 2. Recurso `disponibilidad` (EP01 · HU-03) — Alumno, público sin sesión

| Método | Ruta | Objetivo | Request | Response OK | Validaciones | HU |
|---|---|---|---|---|---|---|
| GET | `/disponibilidad` | Consulta pública de zonas **activas** con estado derivado | — (sin auth) | `200` `[DisponibilidadZonaDTO]` | Solo zonas `estado=activo`; recalcula en cada llamada | HU-03 |

`DisponibilidadZonaDTO`: `{ idZona, nombre, capacidadTotal, ocupacionActual, espaciosDisponibles, estadoDisponibilidad }` donde `espaciosDisponibles = capacidadTotal - ocupacionActual` y `estadoDisponibilidad ∈ {"Disponible","No disponible"}` (`Disponible` si `>0`). Las zonas inactivas **no** aparecen.

---

## 3. Recurso `validaciones` (EP02 · HU-04) — Operador

| Método | Ruta | Objetivo | Request | Response OK | Validaciones y errores | HU |
|---|---|---|---|---|---|---|
| POST | `/validaciones` | Validar carné + vehículo (lógica, contra base de prueba) | `{ "carne", "placa" }` | `200` `ValidacionResponseDTO` | Ver reglas abajo | HU-04 |

`ValidacionResponseDTO`: `{ usuarioValido, vehiculoAutorizado, aprobado, motivo, usuario?, vehiculos? }`.

Reglas evaluadas **en orden** (Diagrama 12):
1. Carné no existe en `usuario_prueba` → `aprobado=false`, `motivo="Carné no registrado"`.
2. Carné existe pero `fecha_vigencia < hoy` o `estado=inactivo` → `motivo="Carné no vigente"`.
3. Carné vigente pero la placa no coincide con un vehículo **activo** del usuario → `motivo="Vehículo no autorizado"`.
4. Todo correcto → `aprobado=true`, `motivo="Validación aprobada"`, habilita el paso de registro.

> HTTP `200` en todos los casos (la validación "rechazada" es un resultado de negocio, no un error de transporte). El campo `aprobado` gobierna el frontend. *Decisión D-07: se prefiere `200` + payload sobre `422`, porque el operador necesita el detalle del motivo y los datos del usuario para mostrar la tarjeta.*

---

## 4. Recurso `movimientos` (EP02 · HU-05, HU-06 / EP04 · HU-11, HU-12) — Operador y Responsable

| Método | Ruta | Objetivo | Request | Response OK | Validaciones y errores | HU |
|---|---|---|---|---|---|---|
| POST | `/movimientos` | Registrar ingreso/salida (transaccional con aforo) | `{ "tipo", "idZona", "carne", "placa" }` | `201` `MovimientoDTO` + aforo actualizado (`ocupacionActual`, `espaciosDisponibles`, `estadoDisponibilidad`) | Ver reglas abajo | HU-05, HU-06 |
| GET | `/movimientos` | Historial con filtros opcionales | query: `?zona=&fechaInicio=&fechaFin=&tipo=` | `200` `[MovimientoDTO]`; si vacío `[]` (UI "No hay movimientos registrados") | `422` "Rango de fechas inválido" si `fechaInicio > fechaFin` | HU-11, HU-12 |

**Reglas del POST (Diagramas 13 y 14):**

Para `tipo=INGRESO`:
- Requiere validación aprobada de `{carne, placa}` (el `MovimientoService` invoca `ValidacionService`). Si falla → `422` "Movimiento bloqueado: validación fallida" (no se inserta nada).
- Requiere `espacios_disponibles > 0`. Si `= 0` → `422` "Zona No disponible".
- Éxito: INSERT movimiento + `ocupacion_actual += 1` **en una transacción**; recalcula estado.

Para `tipo=SALIDA`:
- Requiere `ocupacion_actual > 0`. Si `= 0` → `422` "No hay ocupación para registrar una salida".
- Éxito: INSERT movimiento + `ocupacion_actual -= 1` **en una transacción**; recalcula estado.

Comunes: zona debe existir y estar `activa` (`404` / `422` según caso); se respeta `0 ≤ ocupacion_actual ≤ capacidad_total`.

`MovimientoDTO`: `{ idMovimiento, idZona, nombreZona, carne, nombreUsuario, placa, tipoMovimiento, fechaHora }`.

---

## 5. Recurso `usuarios` (EP03 · HU-07–HU-10) — Administrador · Release 02

| Método | Ruta | Objetivo | Request | Response OK | Validaciones y errores | HU |
|---|---|---|---|---|---|---|
| GET | `/usuarios` | Listar/filtrar | query: `?filtro=` (carné o nombre) | `200` `[UsuarioDTO]` (con sus vehículos); filtro vacío = todos | — | HU-10 |
| GET | `/usuarios/{id}` | Obtener uno | — | `200` `UsuarioDTO` | `404` | HU-08 |
| POST | `/usuarios` | Registrar usuario (+ vehículo(s)) | `{ "carne", "nombreCompleto", "fechaVigencia", "vehiculos":[{placa,marcaModelo}] }` | `201` `UsuarioDTO` + msg "Usuario registrado correctamente" | `409` "El carné ya está registrado"; `400`/`422` campos obligatorios vacíos (resaltar campos) | HU-07 |
| PUT | `/usuarios/{id}` | Editar usuario/vehículo | `UsuarioDTO` | `200` + msg "Datos actualizados correctamente" | `422`/`400` datos inválidos; `404` | HU-08 |
| DELETE | `/usuarios/{id}` | Desactivar (lógico) | — | `200` (deja de ser autorizado en validación) | `404` | HU-09 |

## 6. Recurso `vehiculos` (EP03 · HU-07–HU-10) — Administrador · Release 02

| Método | Ruta | Objetivo | Request | Response OK | Errores | HU |
|---|---|---|---|---|---|---|
| GET | `/vehiculos` | Listar/filtrar | query: `?filtro=` (placa) | `200` `[VehiculoDTO]` | — | HU-10 |
| POST | `/vehiculos` | Registrar vehículo de un usuario | `{ "idUsuario", "placa", "marcaModelo" }` | `201` `VehiculoDTO` | `409` placa duplicada del usuario; `404` usuario inexistente | HU-07 |
| PUT | `/vehiculos/{id}` | Editar vehículo | `VehiculoDTO` | `200` | `404` | HU-08 |
| DELETE | `/vehiculos/{id}` | Desactivar (lógico) | — | `200` | `404` | HU-09 |

`UsuarioDTO`: `{ idUsuario, carne, nombreCompleto, fechaVigencia, estado, vehiculos:[VehiculoDTO] }`.
`VehiculoDTO`: `{ idVehiculo, idUsuario, placa, marcaModelo, estado }`.

---

## 7. Recurso `reportes` (EP04 · HU-13) — Responsable administrativo · Release 02

| Método | Ruta | Objetivo | Request | Response OK | Validaciones y errores | HU |
|---|---|---|---|---|---|---|
| GET | `/reportes/ocupacion` | Reporte por zona/periodo + ranking de demanda | query: `?fechaInicio=&fechaFin=` | `200` `ReporteOcupacionDTO` | `422` "Rango de fechas inválido"; `422` "No hay datos suficientes para generar el reporte" si no hay movimientos | HU-13 |

`ReporteOcupacionDTO`: `{ periodo:{fechaInicio,fechaFin}, porZona:[{ nombreZona, ingresos, salidas, totalMovimientos }], ranking:[{ nombreZona, totalMovimientos }] }` (ranking ordenado desc por `totalMovimientos`).

---

## 8. Resumen de recursos ↔ contextos HTTP

| Contexto (`createContext`) | Controller | Release | Actor |
|---|---|---|---|
| `/zonas` | `ZonaController` | R01 | Administrador |
| `/disponibilidad` | `DisponibilidadController` | R01 | Alumno (público) |
| `/validaciones` | `ValidacionController` | R01 | Operador |
| `/movimientos` | `MovimientoController` | R01 (+GET R02) | Operador / Responsable |
| `/usuarios` | `UsuarioController` | R02 | Administrador |
| `/vehiculos` | `VehiculoController` | R02 | Administrador |
| `/reportes` | `ReporteController` | R02 | Responsable |

---

## 9. Convenciones transversales

- `Content-Type: application/json` en todas las respuestas con cuerpo.
- CORS habilitado (`CorsFilter`) en todos los contextos.
- Método no soportado → `405` "Método HTTP no permitido para este recurso".
- Toda regla de negocio se valida **en el backend** (Service), independientemente de la validación del formulario Angular.
- Fechas de query en formato `YYYY-MM-DD`; `fecha_hora` de movimientos en ISO-8601 (adaptador Gson `LocalDateTimeAdapter`).

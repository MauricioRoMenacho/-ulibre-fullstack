# 07 · Matriz de trazabilidad

Trazabilidad de extremo a extremo exigida por el Anexo A y la DoD:
**épica → HU → pantalla (frame) → endpoint → servicio → repositorio → tabla → prueba.**

---

## 1. Matriz principal (épica → HU → pantalla → endpoint → servicio → repositorio → tabla → prueba)

| Épica | HU | Frame / Pantalla | Endpoint | Servicio | Repositorio | Tabla(s) | Prueba |
|---|---|---|---|---|---|---|---|
| EP01 | HU-01 Gestionar zonas | F02, F03 | `POST/PUT/DELETE /zonas`, `GET /zonas/{id}` | `ZonaService` | `ZonaRepository` | `zona_estacionamiento` | T-01, T-02, T-03 |
| EP01 | HU-02 Listar zonas activas | F02 | `GET /zonas` | `ZonaService` | `ZonaRepository` | `zona_estacionamiento` | (vacío) listado |
| EP01 | HU-03 Consulta pública disponibilidad | F01 | `GET /disponibilidad` | `DisponibilidadService` | `ZonaRepository` | `zona_estacionamiento` | T-11 |
| EP02 | HU-04 Validar carné y vehículo | F04, F05, F06 | `POST /validaciones` | `ValidacionService` | `UsuarioPruebaRepository`, `VehiculoRepository` | `usuario_prueba`, `vehiculo_autorizado` | T-04, T-05, T-06 |
| EP02 | HU-05 Registrar ingreso | F07 | `POST /movimientos` (INGRESO) | `MovimientoService` (→ `ValidacionService`) | `MovimientoRepository`, `ZonaRepository` | `movimiento_vehicular`, `zona_estacionamiento` | T-07, T-10 |
| EP02 | HU-06 Registrar salida | F07 | `POST /movimientos` (SALIDA) | `MovimientoService` | `MovimientoRepository`, `ZonaRepository` | `movimiento_vehicular`, `zona_estacionamiento` | T-08, T-10 |
| EP03 | HU-07 Registrar usuario y vehículo | F09 | `POST /usuarios`, `POST /vehiculos` | `UsuarioService`, `VehiculoService` | `UsuarioPruebaRepository`, `VehiculoRepository` | `usuario_prueba`, `vehiculo_autorizado` | carné único (409) |
| EP03 | HU-08 Editar usuario/vehículo | F09 | `PUT /usuarios/{id}`, `PUT /vehiculos/{id}` | `UsuarioService`, `VehiculoService` | idem | idem | datos inválidos |
| EP03 | HU-09 Desactivar usuario/vehículo | F09 | `DELETE /usuarios/{id}`, `DELETE /vehiculos/{id}` | `UsuarioService`, `VehiculoService` | idem | idem | desactivación lógica |
| EP03 | HU-10 Listar y filtrar | F08 | `GET /usuarios?filtro=`, `GET /vehiculos?filtro=` | `UsuarioService`, `VehiculoService` | idem | idem | filtro vacío = todos |
| EP04 | HU-11 Visualizar historial | F10 | `GET /movimientos` | `MovimientoService` | `MovimientoRepository` | `movimiento_vehicular` | (vacío) historial |
| EP04 | HU-12 Filtrar historial | F10 | `GET /movimientos?zona=&fechaInicio=&fechaFin=&tipo=` | `MovimientoService` | `MovimientoRepository` | `movimiento_vehicular` | T-09 |
| EP04 | HU-13 Reportes de ocupación | F11 | `GET /reportes/ocupacion?fechaInicio=&fechaFin=` | `ReporteService` | `MovimientoRepository`, `ZonaRepository` | `movimiento_vehicular`, `zona_estacionamiento` | T-12 |

---

## 2. Matriz de frames F01–F11 (frame → figura → HU → actor → ruta → endpoints → entidades → tablas)

| Frame | Figura (informe) | HU | Actor | Ruta Angular | Endpoints | Entidad(es) | Tabla(s) | Release·Sprint | Base (auditoría) |
|---|---|---|---|---|---|---|---|---|---|
| F01 Consulta pública (móvil) | Fig. 3.2 | HU-03 | Alumno conductor | `/disponibilidad` | `GET /disponibilidad` | Zona | `zona_estacionamiento` | R01·S1 | M1 tal cual |
| F02 Panel de zonas (listado) | Fig. 3.1 | HU-01, HU-02 | Administrador | `/admin/zonas` | `GET /zonas`, `DELETE /zonas/{id}` | Zona | `zona_estacionamiento` | R01·S1 | Nuevo |
| F03 Registrar/editar zona + desactivar | Fig. 3.1 | HU-01 | Administrador | `/admin/zonas/nueva`, `/editar/:id` | `POST/PUT /zonas`, `GET /zonas/{id}` | Zona | `zona_estacionamiento` | R01·S1 | Nuevo |
| F04 Lectura de carné (paso 1) | Fig. 3.3 | HU-04 | Operador | `/operador/validacion` | (entrada; dispara `POST /validaciones`) | UsuarioPrueba | `usuario_prueba` | R01·S2 | M2 corregido |
| F05 Validación aprobado (paso 2) | Fig. 3.3 | HU-04 | Operador | `/operador/validacion` | `POST /validaciones` | UsuarioPrueba, VehiculoAutorizado | `usuario_prueba`, `vehiculo_autorizado` | R01·S2 | M3 corregido |
| F06 Validación rechazado (paso 3 bloqueado) | Fig. 3.3 | HU-04 | Operador | `/operador/validacion` | `POST /validaciones` | UsuarioPrueba, VehiculoAutorizado | `usuario_prueba`, `vehiculo_autorizado` | R01·S2 | Nuevo |
| F07 Registro de movimiento + estados + confirmación | Fig. 3.4 | HU-05, HU-06 | Operador | `/operador/movimiento` | `POST /movimientos` | Movimiento, Zona | `movimiento_vehicular`, `zona_estacionamiento` | R01·S3 | M4 corregido |
| F08 Usuarios y vehículos (listado + filtro) | Fig. 4.1 | HU-10 | Administrador | `/admin/usuarios` | `GET /usuarios?filtro=`, `GET /vehiculos?filtro=` | UsuarioPrueba, VehiculoAutorizado | `usuario_prueba`, `vehiculo_autorizado` | R02·S1-2 | Nuevo |
| F09 Registrar/editar usuario+vehículo + desactivar | Fig. 4.1 | HU-07, HU-08, HU-09 | Administrador | `/admin/usuarios/nuevo`, `/editar/:id` | `POST/PUT/DELETE /usuarios`, `/vehiculos` | UsuarioPrueba, VehiculoAutorizado | `usuario_prueba`, `vehiculo_autorizado` | R02·S1-2 | Nuevo |
| F10 Historial con filtros | Fig. 4.2 | HU-11, HU-12 | Responsable administrativo | `/reportes/historial` | `GET /movimientos?...` | Movimiento | `movimiento_vehicular` | R02·S3-4 | M5 corregido |
| F11 Reportes de ocupación (por zona/periodo + ranking) | Fig. 4.3 | HU-13 | Responsable administrativo | `/reportes/ocupacion` | `GET /reportes/ocupacion?...` | Movimiento, Zona | `movimiento_vehicular`, `zona_estacionamiento` | R02·S3-4 | Nuevo |

---

## 3. Trazabilidad de reglas de negocio → prueba

| Regla de negocio (Anexo A) | Dónde se implementa | Prueba |
|---|---|---|
| `espacios_disponibles = capacidad_total − ocupacion_actual` | `DisponibilidadService` (derivado) | T-11 |
| Disponible si `>0`, No disponible si `=0` | `DisponibilidadService` | T-11 |
| `capacidad_total > 0` | `ZonaService` + CHECK tabla | T-01 |
| nombre de zona único | `ZonaService` + UNIQUE | T-02 |
| `capacidad_total ≥ ocupacion_actual` | `ZonaService` (editar) + CHECK | T-03 |
| Ingreso requiere carné registrado, vigente, vehículo autorizado, zona activa, espacios > 0 | `MovimientoService` → `ValidacionService` | T-04, T-05, T-06, T-07 |
| Salida requiere ocupación > 0 | `MovimientoService` | T-08 |
| `0 ≤ ocupacion_actual ≤ capacidad_total` | CHECK tabla + transacción `FOR UPDATE` | T-10 |
| Registro de movimiento + actualización de ocupación en una transacción | `MovimientoRepository` | T-10 |
| `fecha_inicio ≤ fecha_fin` | `MovimientoService` / `ReporteService` | T-09 |
| Reportes requieren movimientos | `ReporteService` | T-12 |

---

## 4. Trazabilidad con los diagramas del Cap. 5

| Diagrama (figura) | Cubre | Frame / Endpoint |
|---|---|---|
| D10 / Fig. 5.10 Secuencia registrar zona | HU-01 | F03 / `POST /zonas` |
| D11 / Fig. 5.11 Secuencia consulta pública | HU-03 | F01 / `GET /disponibilidad` |
| D12 / Fig. 5.12 Secuencia validar carné+vehículo | HU-04 | F04–F06 / `POST /validaciones` |
| D13 / Fig. 5.13 Secuencia registrar ingreso | HU-05 | F07 / `POST /movimientos` |
| D14 / Fig. 5.14 Secuencia registrar salida | HU-06 | F07 / `POST /movimientos` |
| D15 / Fig. 5.15 Secuencia historial + reporte | HU-11–13 | F10, F11 / `GET /movimientos`, `/reportes/ocupacion` |
| D16 / Fig. 5.16 Base de datos | modelo relacional | doc 03 |
| D17 / Fig. 5.17 Componentes | 5 módulos backend | doc 02 §3 |
| D18 / Fig. 5.18 Despliegue | 3 clientes + app + BD | doc 02 + infra |

Todos los actores usan la nomenclatura canónica del Cap. 5: **Alumno conductor · Operador de vigilancia · Administrador del sistema · Responsable administrativo**; y las entidades: **zona_estacionamiento · usuario_prueba · vehiculo_autorizado · movimiento_vehicular**.

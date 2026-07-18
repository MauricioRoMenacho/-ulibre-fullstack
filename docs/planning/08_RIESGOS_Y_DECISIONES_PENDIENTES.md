# 08 · Riesgos y decisiones pendientes

Consolida las contradicciones, vacíos y decisiones técnicas no definidas detectadas al cruzar las fuentes (Tarea 15), y las decisiones de diseño (D-xx) referenciadas en los demás documentos. En cualquier contradicción funcional **prevalece el Anexo A**.

---

## 1. Decisiones técnicas tomadas (con justificación)

| ID | Decisión | Justificación | Impacto |
|---|---|---|---|
| D-01 | Trabajar sin GitHub: `ULibre-FullStack` es carpeta local; Nexus es zip de referencia | Instrucciones nuevas (modalidad sin GitHub). La ausencia de GitHub no bloquea | Se entrega ZIP descargable por bloque |
| D-02 | `ConexionDB` abre **una conexión por petición** (no `Connection` estática compartida como Nexus) | El singleton estático de Nexus no es seguro con `newCachedThreadPool` ni con transacciones concurrentes de aforo | Backend seguro; mínima desviación del patrón de referencia |
| D-03 | Vigencia del carné como `fecha_vigencia DATE` (vigente si `≥ hoy`) | Hace el escenario "carné no vigente" data-driven y testeable | Seed incluye un carné con fecha pasada |
| D-04 | `marca_modelo` es opcional (`NULL`) | El Cap. 5 lo marca "pendiente de validación por el equipo" | Sin efecto en validación |
| D-05 | Reportes por **consulta agregada** parametrizada, no por vista SQL fija | El filtro por periodo es más flexible en consulta que en vista | `vista_reporte_ocupacion` queda opcional |
| D-06 | `ocupacion_actual` de S1/S2/S3 se **siembra directamente**; los movimientos semilla son solo para historial/reportes | Reproduce el estado de demo (225/280) sin exigir cientos de movimientos | Documentado como simplificación de demo (no reconciliar aforo con nº de movimientos semilla) |
| D-07 | La validación (`POST /validaciones`) responde `200` con `aprobado` y `motivo`, incluso al rechazar | El operador necesita el motivo y los datos del usuario; el rechazo es resultado de negocio, no error de transporte | El registro de ingreso sí devuelve `422` si la validación previa falla |
| D-08 | Navegación de la demo por **portal/landing no funcional** con enlaces por actor | Instrucciones prohíben una pantalla funcional de selección de actores; se permite acceso por ruta directa | No es un selector de roles con lógica |
| D-09 | Paquete Java `pe.ulima.ulibre.be`; context-path `ULibreBE/api`; DB `ulibre_db`/`admin_ulibre` | No arrastrar el dominio `hwongu/nexus`; mantener convención de la referencia | Consistencia de nombres |
| D-10 | Se añade `ReglaNegocioException` → HTTP `422` | Separar reglas de negocio (aforo/validación/rango) de integridad (409) y recurso (404) | Contrato de errores más claro |

---

## 2. Contradicciones detectadas (resueltas con jerarquía del Anexo A)

| # | Contradicción | Fuentes en conflicto | Resolución |
|---|---|---|---|
| C-01 | Actor del historial/reportes: los mockups (M5) usan "Administrador(a)" | Mockup PNG vs Anexo A / auditoría | Prevalece Anexo A: **Responsable administrativo** (EP04). Corregir cabecera y navegación |
| C-02 | Filtro "Buscar placa/usuario" en el historial | Prototipo/mockup vs HU-12 | HU-12 solo define zona, rango de fechas y tipo. **Eliminar** ese filtro |
| C-03 | Código de prueba "Docente" en la lectura de carné | Mockup vs supuesto del Informe (usuario principal: alumno) | Reemplazar por un **segundo alumno** |
| C-04 | KPIs de ocupación dentro del historial | Mockup M5 vs HU-13 | Los KPIs pertenecen a **Reportes (F11)**, no al historial (F10) |
| C-05 | Ítem de navegación "Panel"/dashboard | Prototipo vs Anexo A | No existe HU de dashboard. **Eliminar** |
| C-06 | Registrar zona "con ocupación actual" (HU-01) vs secuencia D10 que inserta con `ocupacion_actual = 0` | Anexo A (texto HU-01) vs Cap. 5 (D10) | Al **registrar**, la ocupación inicia en 0; la ocupación de demo (S1/S2/S3) se siembra por seed. La edición no permite fijar capacidad < ocupación |
| C-07 | "Auditoría de mockups y pantallas.pdf" fue entregada como **HTML** (`.dc.html`), no PDF | Instrucciones del proyecto vs archivo real | Mismo contenido; se usa el HTML como fuente de la auditoría visual |

---

## 3. Vacíos / puntos no definidos en las fuentes

| # | Vacío | Propuesta (a confirmar) |
|---|---|---|
| V-01 | El Anexo A no define historia de inicio de sesión ni portada | Portal no funcional con enlaces por actor (D-08) |
| V-02 | No se define formato exacto del carné ni de la placa | Carné = código de alumno (8 dígitos); placa `AAA-000`. Solo validación de formato ligera; la autoridad es la coincidencia en BD |
| V-03 | No se define zona por defecto ni cómo se elige la zona en el registro de movimiento | Selector de zona (chips S1/S2/S3) en F07, alimentado por `GET /disponibilidad` |
| V-04 | Cantidad y distribución de movimientos semilla | Ajustar en implementación para que el ranking de demanda (HU-13) sea demostrable |
| V-05 | Manejo de zona activa/inactiva en el registro de movimiento | Un movimiento solo se permite sobre zona `activa`; zona inactiva → `422`/`404` |
| V-06 | Zona horaria de `fecha_hora` | Usar hora del servidor (`CURRENT_TIMESTAMP`); documentar en README |
| V-07 | Paginación del historial | No exigida por el Anexo A. Se omite en R02 (posible mejora futura) |

---

## 4. Riesgos técnicos

| # | Riesgo | Severidad | Mitigación |
|---|---|---|---|
| R-01 | Condición de carrera al actualizar `ocupacion_actual` con varios ingresos simultáneos | Media | `SELECT … FOR UPDATE` + re-chequeo dentro de la transacción; `CHECK` de tabla como red de seguridad |
| R-02 | Conexión JDBC mal gestionada (fugas) | Media | Conexión por petición con `try/finally` + `close()` (D-02); revisar en pruebas de integración |
| R-03 | CORS bloqueando la consulta pública o el frontend | Baja | `CorsFilter` en todos los contextos (heredado de Nexus) |
| R-04 | Postgres 18: comportamiento de `IDENTITY`/`citext` en el contenedor | Baja | `CREATE EXTENSION citext` en `init.sql`; probar `docker compose up` limpio |
| R-05 | Puertos ocupados (5433/9090/80) en la máquina del evaluador | Baja | Documentar y permitir override por variables de entorno |
| R-06 | Divergencia entre `1_DataBase/.../init.sql` y `4_Infraestructure/database/init.sql` | Media | Mantener un único esquema fuente y copiarlo; nota en README |
| R-07 | Reglas de negocio implementadas solo en frontend | Alta (calidad) | Toda regla se valida en el `Service` del backend; las pruebas T-01…T-12 lo verifican |

---

## 5. Decisiones que requieren tu aprobación antes de implementar

1. **D-02 / D-09:** ¿confirmas la conexión JDBC por petición y los nombres `pe.ulima.ulibre.be` / `ULibreBE/api` / `ulibre_db`?
2. **D-03:** ¿vigencia como fecha (recomendado) o como flag booleano `vigente`?
3. **D-06:** ¿aceptas sembrar `ocupacion_actual` directamente para la demo (recomendado), o prefieres que el aforo se derive de movimientos semilla?
4. **D-08 / V-01:** ¿portal de navegación no funcional, o navegación por URL directa sin portada?
5. **Alcance del ZIP por bloque:** ¿un ZIP al cierre de cada bloque (recomendado) o solo al cierre de cada Release?

---

## 6. Estado de la fase

Los 8 documentos de planificación están completos en `ULibre-FullStack/docs/planning/`. **No se ha modificado** ningún artefacto de producción (SQL, backend, frontend, Docker, pruebas). Según lo pedido, el proceso **se detiene aquí a la espera de tu aprobación** antes de comenzar el Bloque 0 de implementación.

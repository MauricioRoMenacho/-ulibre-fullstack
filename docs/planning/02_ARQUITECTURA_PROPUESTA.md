# 02 · Arquitectura propuesta de ULibre

**Base arquitectónica:** NexusMonolitico (Apache-2.0) — se adapta la *carcasa* técnica al dominio de ULibre.
**Stack:** PostgreSQL 18 · Java 21 nativo · `com.sun.net.httpserver.HttpServer` · Maven · Gson · JDBC · JUnit 5 · Mockito · Angular 19 + TypeScript · Docker / Docker Compose · Postman.
**Restricción:** monolito. Sin microservicios, API Gateway, Eureka, Config Server, microfrontends ni múltiples bases de datos.

---

## 1. Paquete backend (raíz Java)

Se cambia el paquete `net.hwongu.nexus.be` por **`pe.ulima.ulibre.be`** (dominio propio; sin arrastrar `hwongu/nexus`). Se conserva el sufijo `be` (back-end) y la separación en capas `config / controller / dto / entity / exception / repository / service / util`.

---

## 2. Árbol final completo propuesto

```
ULibre-FullStack/
│
├── 1_DataBase/
│   └── ULibreDb/
│       ├── docker-compose.yml            # Postgres 18 aislado para desarrollo (puerto 5433)
│       └── init.sql                      # Esquema + seed S1/S2/S3 (fuente única del modelo de datos)
│
├── 2_BackEnd/
│   └── ULibreBackEnd/
│       ├── pom.xml                       # Java 21, PostgreSQL, Gson, JUnit5, Mockito, assembly fat-JAR
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/pe/ulima/ulibre/be/
│       │   │   │   ├── App.java                       # HttpServer + contextos + CorsFilter
│       │   │   │   ├── config/
│       │   │   │   │   ├── ConexionDB.java            # Conexión por petición (adaptada)
│       │   │   │   │   ├── ConfiguracionApp.java      # Lee config.properties + env vars
│       │   │   │   │   └── CorsFilter.java
│       │   │   │   ├── controller/
│       │   │   │   │   ├── ZonaController.java              # /zonas (admin)
│       │   │   │   │   ├── DisponibilidadController.java    # /disponibilidad (público)
│       │   │   │   │   ├── ValidacionController.java        # /validaciones
│       │   │   │   │   ├── MovimientoController.java        # /movimientos
│       │   │   │   │   ├── UsuarioController.java           # /usuarios (R02)
│       │   │   │   │   ├── VehiculoController.java          # /vehiculos (R02)
│       │   │   │   │   └── ReporteController.java           # /reportes (R02)
│       │   │   │   ├── dto/
│       │   │   │   │   ├── ZonaDTO.java
│       │   │   │   │   ├── DisponibilidadZonaDTO.java       # incluye espacios_disponibles + estado (derivados)
│       │   │   │   │   ├── ValidacionRequestDTO.java / ValidacionResponseDTO.java
│       │   │   │   │   ├── MovimientoDTO.java / MovimientoRequestDTO.java
│       │   │   │   │   ├── UsuarioDTO.java / VehiculoDTO.java
│       │   │   │   │   └── ReporteOcupacionDTO.java / RankingZonaDTO.java
│       │   │   │   ├── entity/
│       │   │   │   │   ├── Zona.java
│       │   │   │   │   ├── UsuarioPrueba.java
│       │   │   │   │   ├── VehiculoAutorizado.java
│       │   │   │   │   └── Movimiento.java
│       │   │   │   ├── exception/
│       │   │   │   │   ├── ULibreException.java
│       │   │   │   │   ├── DataIntegrityViolationException.java   # → 409
│       │   │   │   │   ├── ResourceNotFoundException.java         # → 404
│       │   │   │   │   └── ReglaNegocioException.java             # → 422 (regla de aforo/validación)
│       │   │   │   ├── repository/
│       │   │   │   │   ├── CrudRepository.java                    # interfaz genérica
│       │   │   │   │   ├── ZonaRepository.java
│       │   │   │   │   ├── UsuarioPruebaRepository.java
│       │   │   │   │   ├── VehiculoRepository.java
│       │   │   │   │   └── MovimientoRepository.java              # transacción movimiento + aforo
│       │   │   │   ├── service/
│       │   │   │   │   ├── ZonaService.java
│       │   │   │   │   ├── DisponibilidadService.java
│       │   │   │   │   ├── ValidacionService.java
│       │   │   │   │   ├── MovimientoService.java
│       │   │   │   │   ├── UsuarioService.java
│       │   │   │   │   ├── VehiculoService.java
│       │   │   │   │   └── ReporteService.java
│       │   │   │   └── util/
│       │   │   │       ├── LocalDateTimeAdapter.java
│       │   │   │       └── RutaHttpUtil.java
│       │   │   └── resources/
│       │   │       └── config.properties                 # server.port, context-path, db.*
│       │   └── test/java/pe/ulima/ulibre/be/service/
│       │       ├── ZonaServiceTest.java
│       │       ├── ValidacionServiceTest.java
│       │       ├── MovimientoServiceTest.java
│       │       └── ReporteServiceTest.java
│       └── GUIA_DE_PRUEBAS.md
│
├── 3_FrontEnd/
│   └── ULibreFrontEnd/
│       ├── package.json                  # Angular 19
│       ├── angular.json / tsconfig*.json
│       └── src/
│           ├── app/
│           │   ├── app.config.ts         # provideRouter + provideHttpClient
│           │   ├── app.routes.ts         # rutas directas por actor (sin login/guard)
│           │   ├── core/
│           │   │   ├── constants/api-endpoints.ts
│           │   │   ├── layout/           # shell + navegación por actor
│           │   │   ├── models/           # zona, disponibilidad, usuario, vehiculo, movimiento, reporte
│           │   │   └── services/         # zonas, disponibilidad, validacion, movimientos, usuarios, vehiculos, reportes
│           │   └── features/
│           │       ├── disponibilidad/               # F01 (público, móvil)
│           │       ├── operador/
│           │       │   ├── validacion/               # F04–F06 (stepper 3 pasos)
│           │       │   └── movimiento/               # F07
│           │       ├── admin/
│           │       │   ├── zonas/  (+ zona-form)     # F02–F03
│           │       │   └── usuarios/ (+ usuario-form)# F08–F09
│           │       └── reportes/
│           │           ├── historial/                # F10
│           │           └── ocupacion/                # F11
│           └── environments/             # environment.ts, .development.ts, .prod.ts
│
├── 4_Infraestructure/
│   ├── docker-compose.yml                # postgres:18 + backend (temurin 21) + frontend (nginx)
│   ├── database/init.sql                 # copia sincronizada del esquema + seed
│   ├── deploy/.gitkeep                   # fat JAR de salida
│   ├── frontend/.gitkeep                 # build de Angular
│   └── nginx/default.conf                # sirve Angular en sub-ruta /ULibreFrontEnd
│
├── 5_Test/
│   └── Postman/
│       ├── ULibre.postman_collection.json
│       └── ULibre.postman_environment.json
│
├── docs/
│   ├── planning/                         # este conjunto de 8 documentos
│   ├── README (atribución + instrucciones)
│   └── diagramas/                        # PNG del Cap. 5 (Anexo B)
│
├── LICENSE                               # Apache-2.0 (heredado de la referencia)
└── README.md                             # atribución a NexusMonolitico + guía de ejecución
```

---

## 3. Arquitectura lógica (capas)

Se respeta el flujo del Cap. 5 (Diagramas 10–15) y del diagrama de componentes (Fig. 5.17):

```
Angular (cliente)  ──HTTP/REST/JSON──►  Controller (HttpHandler + Gson)
                                              │
                                              ▼
                                         Service (reglas de negocio + validaciones)
                                              │
                                              ▼
                                         Repository (JDBC + transacciones)
                                              │
                                              ▼
                                         PostgreSQL 18
```

- **Controller:** traduce HTTP↔objetos, códigos de estado, serialización Gson. No contiene reglas de negocio.
- **Service:** hogar de TODAS las reglas críticas (aforo, validación de acceso, rango de fechas). Las validaciones viven aquí aunque también existan en el frontend.
- **Repository:** acceso JDBC y control transaccional.
- **Dependencia interna obligatoria:** `MovimientoService` → `ValidacionService` (Diagrama 13: el ingreso exige validación aprobada).

**5 módulos lógicos** (Fig. 5.17): consulta pública (EP01/HU-03), administración (zonas EP01 + usuarios/vehículos EP03), validación (EP02/HU-04), movimientos (EP02/HU-05–06), reportes (EP04/HU-11–13). Todos en **un backend único** contra **una sola base de datos**.

---

## 4. Matriz de decisión Nexus → ULibre (archivo por archivo)

Leyenda: **Conservar** (referencia, no se copia) · **Copiar y adaptar** (se reutiliza el patrón cambiando dominio) · **Reemplazar** (misma responsabilidad, contenido nuevo) · **Eliminar** (no aplica a ULibre) · **Crear desde cero** (sin equivalente en Nexus).

### 4.1 Infraestructura y raíz

| Artefacto Nexus | Decisión | Nota |
|---|---|---|
| `4_Infraestructure/docker-compose.yml` | Copiar y adaptar | Renombrar servicios/DB/context-path; mantener postgres:18, temurin 21, nginx |
| `4_Infraestructure/database/init.sql` | Reemplazar | Esquema ULibre + seed S1/S2/S3 (ver doc 03) |
| `4_Infraestructure/nginx/default.conf` | Copiar y adaptar | Cambiar `/NexusFrontEnd` → `/ULibreFrontEnd` |
| `4_Infraestructure/deploy/.gitkeep`, `frontend/.gitkeep` | Copiar y adaptar | Mismos puntos de montaje |
| `1_DataBase/NexusDb/{docker-compose.yml,init.sql}` | Copiar y adaptar | BD de desarrollo aislada |
| `LICENSE` (Apache-2.0) | Conservar | Se incluye tal cual (licencia del material de referencia) |
| `README.md` | Reemplazar | Nuevo README con atribución + ejecución |
| `.gitignore` | Copiar y adaptar | Base Java/Node |

### 4.2 Backend

| Artefacto Nexus | Decisión | Equivalente ULibre |
|---|---|---|
| `pom.xml` | Copiar y adaptar | Cambiar groupId/artifactId/mainClass; **mismas dependencias y assembly** |
| `App.java` | Copiar y adaptar | Registrar contextos `/zonas`, `/disponibilidad`, `/validaciones`, `/movimientos`, `/usuarios`, `/vehiculos`, `/reportes` |
| `config/ConexionDB.java` | Copiar y adaptar | **Conexión por petición** en vez de `Connection` estática (D-02) |
| `config/ConfiguracionApp.java` | Copiar y adaptar | Sin cambios de fondo |
| `config/CorsFilter.java` | Copiar y adaptar | Igual (habilita el frontend y la consulta pública) |
| `util/RutaHttpUtil.java` | Copiar y adaptar | Igual |
| `util/LocalDateAdapter.java` | Copiar y adaptar | Pasar a `LocalDateTimeAdapter` (movimientos usan fecha-hora) |
| `exception/*` | Copiar y adaptar | + añadir `ReglaNegocioException` (422) para reglas de aforo/validación |
| `repository/CrudRepository.java` | Copiar y adaptar | Interfaz genérica reutilizable |
| `repository/IngresoRepository.java` | Copiar y adaptar | **Molde** de `MovimientoRepository` (transacción INSERT+UPDATE) |
| `repository/{Categoria,Producto,Usuario}Repository.java` | Reemplazar | → `Zona/UsuarioPrueba/Vehiculo/Movimiento Repository` |
| `controller/*`, `service/*`, `dto/*`, `entity/*` | Reemplazar | Nuevas clases del dominio ULibre |
| Dominio Nexus (Categoria/Producto/Ingreso/DetalleIngreso, stock, revenues) | Eliminar | Fuera de alcance de ULibre |
| `service/*Test.java` | Copiar y adaptar | Reusar patrón JUnit5+Mockito para los tests de ULibre |
| `DisponibilidadController/Service`, `ValidacionController/Service`, `ReporteController/Service` | Crear desde cero | Sin equivalente directo en Nexus |

### 4.3 Frontend

| Artefacto Nexus | Decisión | Equivalente ULibre |
|---|---|---|
| `package.json`, `angular.json`, `tsconfig*` | Copiar y adaptar | Angular 19; renombrar proyecto |
| `app.config.ts` | Copiar y adaptar | `provideRouter` + `provideHttpClient` |
| `app.routes.ts` | Reemplazar | Rutas directas por actor, **sin login/guard** |
| `core/constants/api-endpoints.ts` | Copiar y adaptar | Recursos ULibre |
| `core/services/*.service.ts` | Copiar y adaptar | Molde `inject(HttpClient)` + environment; nuevos servicios de dominio |
| `core/layout/*` | Copiar y adaptar | Shell con navegación por actor + identidad visual de mockups |
| `core/models/*` | Reemplazar | Modelos del dominio ULibre |
| `environments/*` | Copiar y adaptar | `apiBaseUrl` + `apiPrefix` de ULibre |
| `features/{categories,products,users,revenues,dashboard}` | Eliminar | Dominio Nexus |
| `features/auth/login`, `core/auth`, `core/guards` | Eliminar | ULibre no tiene inicio de sesión |
| `features/{disponibilidad,operador,admin,reportes}` | Crear desde cero | Frames F01–F11 (ver doc 05) |

### 4.4 Pruebas de API

| Artefacto Nexus | Decisión |
|---|---|
| `5_Test/Postman/*` | Copiar y adaptar (recrear colección + environment con endpoints ULibre) |

---

## 5. Convenciones heredadas que se mantienen

- Numeración de carpetas `1_…5_` + `docs/`.
- Fat JAR con `maven-assembly-plugin` y `mainClass` de arranque.
- Un `HttpContext` + `CorsFilter` por recurso.
- Transacciones JDBC manuales (`setAutoCommit(false)`/`commit`/`rollback`).
- Configuración por `config.properties` sobreescribible con variables de entorno.
- Frontend: servicios con `environment` (cero URLs hardcodeadas), rutas `recurso / recurso/new / recurso/edit/:id`.

## 6. Diferencias deliberadas respecto de Nexus

1. **Sin autenticación** (no login, no `authGuard`) — la consulta pública es sin sesión y los módulos internos se acceden por ruta directa.
2. **Conexión JDBC por petición** en lugar de `Connection` estática compartida (seguridad transaccional del aforo).
3. **`ReglaNegocioException` (422)** para separar violaciones de regla de negocio (aforo, validación fallida) de errores de integridad (409) y de recurso inexistente (404).
4. **Identidad visual propia** de los mockups (azul `#1e3a6e`, naranja `#e8500f`), no la de Nexus/Material.

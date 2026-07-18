# 01 · Auditoría de repositorios

**Proyecto:** ULibre — Sistema de gestión de disponibilidad de estacionamiento universitario
**Fase:** Auditoría y planificación (sin modificar código de producción)
**Fecha:** 2026-07-17
**Fuentes de verdad (jerarquía):** Anexo A (funcional) → Informe Grupo 04 → Especificaciones Cap. 5 → Auditoría de mockups → Mockups PNG / Prototipo HTML → NexusMonolitico (solo referencia técnica)

---

## 1. Estado de las fuentes y repositorios

### 1.1 Documentos (disponibles)

| Documento | Estado | Rol |
|---|---|---|
| `AnexoA_ULibre_Consolidado.xlsx` | Disponible | Fuente funcional principal (EP01–EP04, HU-01 a HU-13, criterios, reglas, releases/sprints, trazabilidad) |
| `Grupo 04 - Informe.docx` | Disponible | Propósito, alcance, actores, releases, estructura académica, índice de figuras (Fig. 1–21) |
| `Especificaciones_Diagramas_ULibre_Cap5.md.pdf` | Disponible | Actores, casos de uso, 18 diagramas (negocio, secuencia, BD, componentes, despliegue), reglas |
| Auditoría de mockups (`Auditoría de mockups ULibre.dc.html`) | Disponible (entregada como HTML, no PDF) | Veredicto por mockup, 11 frames F01–F11, especificación funcional por pantalla, identidad visual |
| 5 mockups PNG (Pantallas 1–5) | Disponibles | Referencia visual |
| `ULibre Prototipo R01.dc.html` | Disponible | Referencia de diseño e interacción |

### 1.2 Repositorios

| Repositorio | Estado | Permisos |
|---|---|---|
| `hwongu/NexusMonolitico` | Auditado vía GitHub público (rama `main`) | Solo lectura. **Prohibido modificar.** |
| `[TU_USUARIO]/ULibre-FullStack` | **No conectado / no creado** | Único repositorio de trabajo permitido |

> **Bloqueo declarado:** `ULibre-FullStack` no está conectado. Esta fase de planificación puede completarse sin él, pero **la implementación no debe comenzar** hasta que el repositorio esté creado y conectado. Ver `08_RIESGOS_Y_DECISIONES_PENDIENTES.md` (D-01).

---

## 2. Auditoría de NexusMonolitico

**Descripción del repo:** "Repositorio de ejemplo para uso académico de una aplicación monolítica desarrollado en Java, PostgreSQL y Angular".
**Licencia:** Apache-2.0. **Lenguaje principal:** Java. **Rama por defecto:** `main`. **Autor:** Henry Wong (`@hwongu`).

### 2.1 Árbol de carpetas raíz

```
NexusMonolitico/
├── 1_DataBase/NexusDb/            # BD de desarrollo aislada (docker-compose + init.sql)
├── 2_BackEnd/NexusBackEnd/        # Backend Java 21 (Maven)
├── 3_FrontEnd/NexusFrontEnd/      # Frontend Angular 19
├── 4_Infraestructure/            # Orquestación completa (compose, nginx, deploy)
├── 5_Test/Postman/               # Colección + environment Postman
├── LICENSE                       # Apache-2.0
└── README.md
```

Esta es exactamente la **arquitectura de referencia** exigida por las instrucciones (`1_DataBase/`, `2_BackEnd/`, `3_FrontEnd/`, `4_Infraestructure/`, `5_Test/`, `docs/`).

### 2.2 Backend (`2_BackEnd/NexusBackEnd/`)

Estructura de paquetes bajo `src/main/java/net/hwongu/nexus/be/`:

```
be/
├── App.java                      # main(): arranca com.sun.net.httpserver.HttpServer
├── config/
│   ├── ConexionDB.java           # Conexión JDBC (singleton estático Connection)
│   ├── ConfiguracionApp.java     # Lee config.properties + variables de entorno
│   └── CorsFilter.java           # Filtro CORS aplicado por contexto
├── controller/                   # 1 clase por recurso, implements HttpHandler
│   ├── CategoriaController.java
│   ├── ProductoController.java
│   ├── UsuarioController.java
│   └── IngresoController.java
├── dto/                          # CategoriaDTO, ProductoDTO, UsuarioDTO, IngresoDTO, DetalleIngresoDTO
├── entity/                       # Categoria, Producto, Usuario, Ingreso, DetalleIngreso
├── exception/
│   ├── NexusException.java
│   ├── DataIntegrityViolationException.java   # → HTTP 409
│   └── ResourceNotFoundException.java         # → HTTP 404
├── repository/
│   ├── CrudRepository.java       # Interfaz genérica CRUD<T> (insertar/actualizar/eliminar/listar/buscarPorId)
│   ├── CategoriaRepository.java
│   ├── ProductoRepository.java
│   ├── UsuarioRepository.java
│   └── IngresoRepository.java    # Transacción multi-tabla (registrarIngresoCompleto / anularIngreso)
├── service/                      # CategoriaService, ProductoService, UsuarioService, IngresoService
└── util/
    ├── LocalDateAdapter.java     # Adaptador Gson para fechas
    └── RutaHttpUtil.java         # Parseo de path relativo y segmentos numéricos
```

**Dependencias (`pom.xml`):** Java 21 (`maven.compiler.source/target=21`); PostgreSQL JDBC `42.7.3`; Gson `2.10.1`; JUnit Jupiter `5.10.2`; Mockito `5.12.0`. **Empaquetado:** `jar` con `maven-assembly-plugin` (`jar-with-dependencies`, mainClass `net.hwongu.nexus.be.App`) → fat JAR ejecutable.

**Patrones clave identificados (a reutilizar):**

- **Arranque HTTP:** `App.java` crea un `HttpServer` en `server.port`, registra un `HttpContext` por recurso (`contextPath + "/categorias"`, etc.), añade `CorsFilter` a cada contexto, usa `Executors.newCachedThreadPool()` y un shutdown hook.
- **Controller = `HttpHandler`:** `handle()` obtiene ruta relativa con `RutaHttpUtil`, hace `switch` sobre el método HTTP, serializa/deserializa con **Gson**, mapea DTO↔entity, y fija códigos `200/201/204/400/404/405/409/500`. Captura `DataIntegrityViolationException` → 409 y `RuntimeException` → 500.
- **Repository = JDBC puro:** `PreparedStatement`, `Statement.RETURN_GENERATED_KEYS`, y **transacciones manuales** (`cn.setAutoCommit(false)` → `commit()` / `rollback()` en `catch` → `close()` en `finally`). Traduce `SQLState 23503` (FK) a `DataIntegrityViolationException`.
- **Transacción multi-tabla:** `IngresoRepository.registrarIngresoCompleto()` inserta cabecera, inserta detalles en batch y actualiza stock **en una sola transacción**. Es el molde exacto para "registrar movimiento + actualizar ocupación" de ULibre.
- **Configuración:** `config.properties` (`server.port=8080`, `server.context-path=NexusBE/api`, `db.url/user/password`) sobreescribible por variables de entorno (`SERVER_PORT`, `DB_URL`, …).

**Riesgo detectado:** `ConexionDB` mantiene **una única `Connection` estática compartida**. Con `newCachedThreadPool` esto no es seguro para concurrencia ni para transacciones simultáneas. ULibre debe usar **una conexión por petición** (ver D-02 en el doc 08), especialmente para la transacción de aforo.

**Pruebas (`src/test/.../service/`):** JUnit 5 + Mockito. Patrón: `@ExtendWith(MockitoExtension.class)`, `@Mock` al repositorio, `@InjectMocks` al servicio; uso de `when/doNothing/doThrow` + `verify(...).times(n)`. Un test por servicio (Categoria/Producto/Usuario/Ingreso).

### 2.3 Frontend (`3_FrontEnd/NexusFrontEnd/`)

**Angular `^19.2.20`** (standalone), TypeScript `~5.5`, `@angular/material` + `@angular/cdk` (opcionales), RxJS. Estructura:

```
src/
├── app/
│   ├── app.component.*           # Shell raíz
│   ├── app.config.ts             # provideRouter, provideHttpClient
│   ├── app.routes.ts             # Rutas (login + LayoutComponent con children protegidos por authGuard)
│   ├── core/
│   │   ├── auth/auth.service.ts   # (dominio Nexus: login)
│   │   ├── constants/api-endpoints.ts   # API_RESOURCES { categorias, usuarios, productos, ingresos }
│   │   ├── guards/auth.guard.ts   # (dominio Nexus: protección de rutas)
│   │   ├── layout/                # Shell con navegación
│   │   ├── models/                # category/product/user/revenue .model.ts
│   │   └── services/              # *.service.ts con inject(HttpClient)
│   └── features/                  # auth/login, dashboard, categories, products, users, revenues (list + *-form)
└── environments/                  # environment.ts (ancla), environment.development.ts, environment.prod.ts
```

**Patrones clave (a reutilizar):**

- **Servicios:** `inject(HttpClient)` + URL compuesta `${environment.apiBaseUrl}${environment.apiPrefix}${API_RESOURCES.x}`; métodos `get/post/put/delete` que devuelven `Observable`.
- **Environments:** `apiBaseUrl` + `apiPrefix` centralizan el backend (sin URLs hardcodeadas en componentes). ✔ cumple el requisito de ULibre "configurar URL del backend por environment".
- **Rutas:** convención `recurso` (lista), `recurso/new`, `recurso/edit/:id` (formularios).
- **Constantes de endpoints** centralizadas en `api-endpoints.ts`.

**Elementos de dominio Nexus a descartar en ULibre:** `login`, `auth.service`, `auth.guard`, `dashboard`, y los módulos `categories/products/users/revenues` (productos, categorías, ingresos, autenticación, dashboard).

### 2.4 Infraestructura (`4_Infraestructure/`)

```
4_Infraestructure/
├── docker-compose.yml            # 3 servicios: postgres:18 + backend (temurin 21) + frontend (nginx)
├── database/init.sql             # Extensión citext, tablas, seed
├── deploy/.gitkeep               # Aquí se coloca el fat JAR (montado como /app, ejecuta java -jar /app/*.jar)
├── frontend/.gitkeep             # Estáticos de Angular servidos por nginx
└── nginx/default.conf            # Sirve Angular en sub-ruta /NexusFrontEnd
```

**Puertos:** Postgres `5433:5432`; backend `9090:8080`; frontend `80:80`. El backend recibe `DB_URL`, `DB_USER`, `DB_PASSWORD`, `SERVER_PORT`, `SERVER_CONTEXT_PATH` por variables de entorno (resolución DNS interna `postgres-nexus:5432`). `postgres:18` monta `init.sql` en `/docker-entrypoint-initdb.d/`.

`1_DataBase/NexusDb/` contiene un `docker-compose.yml` + `init.sql` **solo para levantar la BD en desarrollo** (aislada del stack completo).

### 2.5 Pruebas de API (`5_Test/Postman/`)

`NexusMonolitico.postman_collection.json` + `NexusMonolitico_Enviroment.postman_environment.json`. Modelo a recrear con los recursos de ULibre.

---

## 3. Auditoría de ULibre-FullStack

**Estado:** repositorio no conectado / presumiblemente vacío. No hay código previo que auditar.

**Implicancia:** ULibre parte **desde cero** clonando la *estructura* (no el dominio) de Nexus. El árbol final propuesto está en `02_ARQUITECTURA_PROPUESTA.md`. Antes de programar debe confirmarse:

1. Nombre real del repo (`[TU_USUARIO]/ULibre-FullStack`) y su conexión.
2. Inclusión del `LICENSE` (Apache-2.0 heredado) y atribución a NexusMonolitico en el `README`.

---

## 4. Conclusión de la auditoría

NexusMonolitico entrega un molde arquitectónico **completo y directamente aplicable** (Java 21 nativo + HttpServer + JDBC transaccional + Maven fat-JAR + Angular 19 + Docker Compose con Postgres 18 + Postman), alineado 1:1 con el stack exigido por ULibre. La adaptación consiste en **conservar la carcasa técnica y reemplazar íntegramente el dominio** (zonas, usuarios de prueba, vehículos, movimientos) descrito por el Anexo A. La matriz de decisión archivo-por-archivo está en `02_ARQUITECTURA_PROPUESTA.md`, sección 4.

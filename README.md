# ULibre-FullStack

Sistema de gestión de disponibilidad de estacionamiento universitario (Universidad de Lima — Ingeniería de Software I, Grupo 04).

Aplicación **full stack monolítica**: PostgreSQL 18 · Java 21 nativo (`com.sun.net.httpserver.HttpServer`) · Maven · Gson · JDBC · JUnit 5 · Mockito · Angular 19 + TypeScript · Docker / Docker Compose · Postman.

---

## Estructura

```
ULibre-FullStack/
├── 1_DataBase/ULibreDb/           # BD de desarrollo aislada (docker-compose + init.sql)
├── 2_BackEnd/ULibreBackEnd/       # Backend Java 21 (Maven, fat JAR)
├── 3_FrontEnd/ULibreFrontEnd/     # Frontend Angular 19
├── 4_Infraestructure/             # Orquestación (compose, nginx, deploy, database)
├── 5_Test/Postman/                # Colección + environment de Postman
├── docs/planning/                 # 8 documentos de planificación
├── LICENSE                        # Apache-2.0 (heredado de la referencia)
└── README.md
```

## Requisitos

- JDK 21, Maven 3.9+
- Node.js 20+ y npm (Angular 19)
- Docker + Docker Compose
- PostgreSQL 18 (o usar el contenedor)

---

## 1. Base de datos (desarrollo)

```bash
cd 1_DataBase/ULibreDb
docker compose up -d          # PostgreSQL 18 en localhost:5433, DB ulibre_db, carga init.sql
```

Credenciales: `admin_ulibre` / `admin_ulibre_123`. El `init.sql` crea las 4 tablas y los datos de demostración (S1=120/94, S2=90/90, S3=70/41).

## 2. Backend (Java 21 + HttpServer)

```bash
cd 2_BackEnd/ULibreBackEnd
mvn clean test           # pruebas unitarias JUnit 5 + Mockito
mvn clean package        # genera target/ULibreBackEnd-jar-with-dependencies.jar
java -jar target/ULibreBackEnd-jar-with-dependencies.jar
```

API en `http://localhost:8080/ULibreBE/api`. Variables de entorno para sobreescribir: `SERVER_PORT`, `SERVER_CONTEXT_PATH`, `DB_URL`, `DB_USER`, `DB_PASSWORD`.

Endpoints principales:

| Método | Ruta | HU |
|---|---|---|
| GET | `/zonas` · `/zonas/{id}` · POST · PUT · DELETE | HU-01, HU-02 |
| GET | `/disponibilidad` (público) | HU-03 |
| POST | `/validaciones` | HU-04 |
| POST/GET | `/movimientos` | HU-05, HU-06, HU-11, HU-12 |
| GET/POST/PUT/DELETE | `/usuarios` · `/vehiculos` | HU-07 a HU-10 |
| GET | `/reportes/ocupacion` | HU-13 |

## 3. Frontend (Angular 19)

```bash
cd 3_FrontEnd/ULibreFrontEnd
npm install
npm start                # dev server en http://localhost:4200 (usa environment.development.ts -> :8080)
# produccion:
npm run build            # genera dist/ulibre-frontend (baseHref /ULibreFrontEnd/, usa environment.prod.ts -> :9090)
```

Rutas por actor (sin login): `/disponibilidad` (F01), `/operador/validacion` (F04–F06), `/operador/movimiento` (F07), `/admin/zonas` (F02–F03), `/admin/usuarios` (F08–F09), `/reportes/historial` (F10), `/reportes/ocupacion` (F11).

## 4. Todo junto con Docker Compose

```bash
# 1) compilar el backend y copiar el fat JAR a la carpeta deploy
cd 2_BackEnd/ULibreBackEnd && mvn clean package
cp target/ULibreBackEnd-jar-with-dependencies.jar ../../4_Infraestructure/deploy/

# 2) compilar el frontend y copiar el build a la carpeta frontend
cd ../../3_FrontEnd/ULibreFrontEnd && npm install && npm run build
cp -r dist/ulibre-frontend/* ../../4_Infraestructure/frontend/

# 3) levantar todo
cd ../../4_Infraestructure
docker compose config        # valida la definicion
docker compose up -d         # postgres:5433 · backend:9090 · frontend(nginx):80
```

- Frontend: `http://localhost/ULibreFrontEnd`
- Backend: `http://localhost:9090/ULibreBE/api`
- BD: `localhost:5433`

## 5. Pruebas de API (Postman)

Importar `5_Test/Postman/ULibre.postman_collection.json` y `ULibre.postman_environment.json`. La variable `baseUrl` apunta a `http://localhost:8080/ULibreBE/api` (usar `baseUrlDocker` = `:9090` con Docker).

---

## Reglas de negocio clave

- `espacios_disponibles = capacidad_total − ocupacion_actual`; `Disponible` si `> 0`, si no `No disponible`.
- Ingreso requiere: carné registrado, vigente, vehículo autorizado, zona activa y espacios `> 0`.
- Salida requiere ocupación `> 0`.
- `0 ≤ ocupacion_actual ≤ capacidad_total`.
- El registro del movimiento y la actualización de la ocupación ocurren **en una misma transacción** (`SELECT … FOR UPDATE`).

## Atribución

La estructura de este proyecto está **inspirada en [NexusMonolitico](https://github.com/hwongu/NexusMonolitico) de Henry Wong (`@hwongu`)**, utilizado como **referencia arquitectónica y técnica de solo lectura**. ULibre **adapta esa arquitectura a un nuevo dominio** (gestión de disponibilidad de estacionamiento) y **no reutiliza** su dominio de productos, categorías, almacén, inventario, ingresos, autenticación ni dashboard.

Este material se emplea **únicamente con fines educativos y académicos**. De acuerdo con la licencia del material de referencia (Apache License 2.0), **queda prohibido su uso comercial o en producción**.

La planificación completa está en `docs/planning/` (8 documentos). El estado de validación del entorno de construcción está en `docs/VALIDACION.md`.

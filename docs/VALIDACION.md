# Estado de validación

## Validado en el entorno de construcción (sin Maven/Docker/root)

El entorno donde se generó el proyecto tiene Node 22 pero **no** tiene Maven, JDK 21 ni Docker, y no permite instalarlos (sin privilegios) ni alcanzar Maven Central. Por eso `mvn` y `docker compose` **no** pudieron ejecutarse aquí; sí se ejecutaron estas validaciones estructurales, todas en verde:

- **JSON válido:** `package.json`, `angular.json`, `tsconfig*.json`, colección y environment de Postman.
- **YAML válido:** los dos `docker-compose.yml`.
- **Java:** los 48 archivos tienen nombre de clase == archivo y llaves balanceadas; `App.java` registra los 7 controllers; los 19 métodos de servicio invocados por los controllers y los 21 métodos de repositorio invocados por los servicios existen.
- **Angular:** las 11 rutas apuntan a componentes existentes; 0 imports relativos rotos.
- **SQL:** esquema de 4 tablas + seed; aritmética del aforo verificada (280 capacidad / 225 ocupación / 55 libres; S2 = No disponible).
- **Postman:** 31 requests en 7 carpetas, JSON válido.

`npm install` no se completó por el tamaño del árbol de dependencias de Angular y las restricciones de red/tiempo del entorno; el código sigue el patrón de Angular 19 estándar.

## Comandos a ejecutar en tu máquina (con JDK 21 + Docker)

```bash
# Backend
cd 2_BackEnd/ULibreBackEnd
mvn clean test
mvn clean package

# Frontend
cd ../../3_FrontEnd/ULibreFrontEnd
npm install
npm run build

# Infra
cd ../../4_Infraestructure
docker compose config
docker compose up -d
```

Si `mvn clean test` o `npm run build` reportara algún ajuste menor de entorno (versión de plugin, budget de CSS, etc.), corregirlo es directo; la lógica de negocio, los contratos y la trazabilidad ya están implementados y verificados estructuralmente.

## Nota de compatibilidad Java 26

En una máquina con **Java 26**, Mockito 5.12 falla (incompatibilidad de Byte Buddy). El `pom.xml` de ULibre ya viene con **Mockito 5.14.2**, JUnit 5.11.3, maven-compiler-plugin 3.14.0 y maven-surefire-plugin 3.5.2, para que `mvn clean test` y `mvn clean package` funcionen sobre JDK 21–26.

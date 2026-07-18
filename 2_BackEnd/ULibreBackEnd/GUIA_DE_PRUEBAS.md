# Guía de pruebas — ULibre Backend

## Pruebas unitarias (JUnit 5 + Mockito)

```bash
mvn clean test
```

Cubren las reglas críticas (mapa T-01 a T-12 del plan):

| Test | Caso |
|---|---|
| ZonaServiceTest | capacidad > 0, nombre único, capacidad ≥ ocupación, registro válido |
| ValidacionServiceTest | carné no registrado / no vigente / vehículo no autorizado / aprobado |
| MovimientoServiceTest | ingreso bloqueado con zona llena, salida bloqueada con ocupación 0, aforo transaccional, rango inválido |
| DisponibilidadServiceTest | estado Disponible / No disponible |
| ReporteServiceTest | rango inválido, datos insuficientes, ranking de demanda |

## Pruebas de API (Postman)

Importar la colección `../../5_Test/Postman/ULibre.postman_collection.json` y el environment `ULibre.postman_environment.json`. Orden sugerido de la demo:

1. `GET /disponibilidad` (S1 Disponible, S2 No disponible, S3 Disponible).
2. `POST /validaciones` con los 4 escenarios de carné/placa.
3. `POST /movimientos` INGRESO válido en S1 → ocupación sube; INGRESO en S2 → 422 "Zona No disponible".
4. `GET /movimientos` y `GET /reportes/ocupacion`.

## Escenarios de datos semilla

- Carné vigente + vehículo autorizado: `20235131` / `ABC-123`.
- Carné no vigente: `20201848` / `GHI-012`.
- Carné no registrado: `99999999`.
- Vehículo no autorizado (inactivo): `20235131` / `XYZ-789`.

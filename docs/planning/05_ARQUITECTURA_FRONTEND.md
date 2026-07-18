# 05 · Arquitectura del frontend (Angular 19)

**Base:** patrón de `NexusFrontEnd` (standalone components, `inject(HttpClient)`, environments, `api-endpoints.ts`), **sin** login, `authGuard`, ni dashboard.
**Regla:** todos los datos de negocio provienen de la API. **Nada de datos hardcodeados** en componentes. La URL del backend se configura por `environment`.
**Identidad visual (auditoría de mockups):** azul institucional `#1e3a6e`, naranja de acción `#e8500f`, fondo gris claro, badges de estado, barras de ocupación, stepper de 3 pasos del operador, chips S1/S2/S3.

---

## 1. Rutas (`app.routes.ts`) — acceso directo por actor, sin sesión

```ts
export const routes: Routes = [
  // Público (alumno, móvil) — F01
  { path: 'disponibilidad', component: DisponibilidadComponent },

  // Operador de vigilancia — F04–F07 (stepper)
  { path: 'operador/validacion', component: ValidacionComponent },   // F04–F06
  { path: 'operador/movimiento', component: MovimientoComponent },   // F07

  // Administrador — zonas (F02–F03) y usuarios/vehículos (F08–F09, R02)
  { path: 'admin/zonas', component: ZonasComponent },                // F02
  { path: 'admin/zonas/nueva', component: ZonaFormComponent },       // F03
  { path: 'admin/zonas/editar/:id', component: ZonaFormComponent },  // F03
  { path: 'admin/usuarios', component: UsuariosComponent },          // F08
  { path: 'admin/usuarios/nuevo', component: UsuarioFormComponent }, // F09
  { path: 'admin/usuarios/editar/:id', component: UsuarioFormComponent },

  // Responsable administrativo — historial (F10) y reportes (F11), R02
  { path: 'reportes/historial', component: HistorialComponent },     // F10
  { path: 'reportes/ocupacion', component: OcupacionComponent },     // F11

  { path: '', redirectTo: 'disponibilidad', pathMatch: 'full' },
  { path: '**', redirectTo: 'disponibilidad' }
];
```

> **No** hay pantalla funcional de selección de actores (prohibido por instrucciones). Para navegar la demo se propone un **portal/landing no funcional** (`core/layout`) con enlaces a las rutas de cada actor — es navegación, no un selector de roles con lógica. Ver decisión abierta D-08 en el doc 08.

---

## 2. Componentes por frame

| Frame | Componente | Ruta | Tipo | Servicios API |
|---|---|---|---|---|
| F01 | `DisponibilidadComponent` | `/disponibilidad` | Vista lista (móvil, público) | `DisponibilidadService.get()` |
| F02 | `ZonasComponent` | `/admin/zonas` | Lista + acciones | `ZonasService.list/desactivar` |
| F03 | `ZonaFormComponent` | `/admin/zonas/(nueva\|editar/:id)` | Formulario reactivo | `ZonasService.create/update/getById` |
| F04–F06 | `ValidacionComponent` | `/operador/validacion` | Stepper 3 pasos | `ValidacionService.validar()` |
| F07 | `MovimientoComponent` | `/operador/movimiento` | Registro + confirmación | `MovimientosService.registrar()`, `DisponibilidadService` |
| F08 | `UsuariosComponent` | `/admin/usuarios` | Lista + filtro | `UsuariosService.list(filtro)` |
| F09 | `UsuarioFormComponent` | `/admin/usuarios/(nuevo\|editar/:id)` | Formulario reactivo (usuario + vehículos) | `UsuariosService`, `VehiculosService` |
| F10 | `HistorialComponent` | `/reportes/historial` | Tabla + filtros | `MovimientosService.historial(filtros)` |
| F11 | `OcupacionComponent` | `/reportes/ocupacion` | Reporte + ranking | `ReportesService.ocupacion(periodo)` |

**Compartidos (`core/layout`):** shell de navegación por actor, cabecera con identidad ULibre, badges/chips reutilizables.

---

## 3. Modelos (`core/models`)

```ts
export interface Zona { idZona:number; nombre:string; capacidadTotal:number; ocupacionActual:number; estado:'activo'|'inactivo'; }
export interface DisponibilidadZona { idZona:number; nombre:string; capacidadTotal:number; ocupacionActual:number; espaciosDisponibles:number; estadoDisponibilidad:'Disponible'|'No disponible'; }
export interface UsuarioPrueba { idUsuario:number; carne:string; nombreCompleto:string; fechaVigencia:string; estado:'activo'|'inactivo'; vehiculos:Vehiculo[]; }
export interface Vehiculo { idVehiculo:number; idUsuario:number; placa:string; marcaModelo?:string; estado:'activo'|'inactivo'; }
export interface Movimiento { idMovimiento:number; idZona:number; nombreZona:string; carne:string; nombreUsuario:string; placa:string; tipoMovimiento:'INGRESO'|'SALIDA'; fechaHora:string; }
export interface ValidacionResponse { usuarioValido:boolean; vehiculoAutorizado:boolean; aprobado:boolean; motivo:string; usuario?:UsuarioPrueba; vehiculos?:Vehiculo[]; }
export interface ReporteOcupacion { periodo:{fechaInicio:string;fechaFin:string}; porZona:{nombreZona:string;ingresos:number;salidas:number;totalMovimientos:number}[]; ranking:{nombreZona:string;totalMovimientos:number}[]; }
```

## 4. Servicios (`core/services`)

Molde idéntico a `categories.service.ts` de Nexus:

```ts
@Injectable({ providedIn: 'root' })
export class ZonasService {
  private http = inject(HttpClient);
  private readonly API = `${environment.apiBaseUrl}${environment.apiPrefix}${API_RESOURCES.zonas}`;
  list()                 { return this.http.get<Zona[]>(this.API); }
  getById(id:number)     { return this.http.get<Zona>(`${this.API}/${id}`); }
  create(z:Partial<Zona>){ return this.http.post<Zona>(this.API, z); }
  update(id:number,z:Partial<Zona>){ return this.http.put(`${this.API}/${id}`, z); }
  desactivar(id:number)  { return this.http.delete(`${this.API}/${id}`); }
}
```

`api-endpoints.ts`:
```ts
export const API_RESOURCES = {
  zonas:'/zonas', disponibilidad:'/disponibilidad', validaciones:'/validaciones',
  movimientos:'/movimientos', usuarios:'/usuarios', vehiculos:'/vehiculos', reportes:'/reportes'
} as const;
```

`environments/environment.development.ts`:
```ts
export const environment = { production:false, apiBaseUrl:'http://localhost:8080', apiPrefix:'/ULibreBE/api' };
```
(`environment.prod.ts` apunta al backend en Docker `http://localhost:9090`.)

## 5. Formularios reactivos y validaciones (frontend, además del backend)

| Formulario | Campos | Validaciones cliente | Mensaje |
|---|---|---|---|
| Zona (F03) | nombre, capacidadTotal | requeridos; `capacidadTotal > 0` | "La capacidad total debe ser mayor que cero" |
| Validación (F04) | carne | requerido (deshabilita "Validar" si vacío) | campo vacío bloquea |
| Movimiento (F07) | idZona, tipo | zona seleccionada; botones deshabilitados por regla de aforo | "Zona No disponible" / "No hay ocupación para registrar una salida" |
| Usuario (F09) | carne, nombreCompleto, fechaVigencia, vehículos[placa] | requeridos; resaltar faltantes | "El carné ya está registrado" (desde backend 409) |
| Historial (F10) | zona, fechaInicio, fechaFin, tipo | `fechaInicio ≤ fechaFin` | "Rango de fechas inválido" |
| Reportes (F11) | fechaInicio, fechaFin | rango válido | "No hay datos suficientes para generar el reporte" |

> Las validaciones de cliente son UX; **la fuente de verdad es el backend**. El frontend siempre muestra el mensaje del backend cuando la respuesta es `4xx`.

## 6. Estados de UI obligatorios (por componente)

- **Carga:** spinner/skeleton mientras el `Observable` no resuelve.
- **Vacío:** F02 "No hay zonas registradas"; F10 "No hay movimientos registrados"; F11 "No hay datos suficientes para generar el reporte".
- **Error:** banner con el `error` del backend (409/422/404/500).
- **Éxito:** toasts/mensajes literales ("Zona registrada correctamente", "Ingreso registrado — ocupación actualizada", etc.).
- **Recálculo visible:** tras registrar un movimiento (F07), la ocupación, los espacios y el estado de la zona se actualizan en pantalla (tarea técnica Sprint 3).

## 7. Conexión con la API

`app.config.ts` provee `provideHttpClient()` y `provideRouter(routes)`. Ningún componente arma URLs: todas pasan por los servicios `core/services` que leen `environment`. El endpoint público `/disponibilidad` no envía credenciales.

---

## 8. Reutilización del prototipo HTML (Claude Design) — Tarea 17

El archivo `ULibre Prototipo R01.dc.html` y los 5 mockups PNG son **referencia de diseño e interacción**, no arquitectura. Se **reconstruyen** con Angular; **no se copia el HTML como estructura**.

### 8.1 Qué aprovechar (tokens y componentes visuales)

- **Paleta e identidad:** naranja `#e8500f` (acciones), azul marino `#1e3a6e` (barra/cabecera), fondo gris claro. Llevar a variables CSS globales en `styles.css`.
- **Badges de estado:** verde/rojo para `Disponible` / `No disponible` / `Ingreso` / `Salida` / `Vigente` / `Autorizado`. Componente `BadgeEstado` reutilizable.
- **Barras de ocupación** con porcentaje y "cap." → componente `BarraOcupacion`.
- **Chips S1/S2/S3** para selección/filtro de zona.
- **Stepper de 3 pasos** del operador (Lectura → Validación → Registro) → estructura del `ValidacionComponent` + `MovimientoComponent`.
- **Marcos de dispositivo:** teléfono para la consulta pública (F01), navegador de escritorio para módulos internos.
- **Estilo de tabla del historial** (cabecera, filas zebra, placa monoespaciada) → `HistorialComponent`.
- **Códigos de prueba** visibles bajo el formulario de lectura (con el caso "Docente" reemplazado por un segundo alumno).

### 8.2 Qué interacciones replicar

- Recalcular la consulta pública al pulsar "Actualizar consulta".
- Deshabilitar "Registrar ingreso" cuando la zona está llena y "Registrar salida" cuando la ocupación es 0.
- Confirmación de desactivación (zonas, usuarios, vehículos).
- Filtros con botón "Limpiar" en el historial.

### 8.3 Qué debe reconstruirse (no copiar del HTML)

- Toda la lógica de datos: el prototipo tiene datos estáticos incrustados; en Angular **todo viene de la API**.
- Los formularios: reconstruir como **formularios reactivos** con validación.
- La navegación: rutas Angular reales, no anclas del HTML.

### 8.4 Qué NO debe copiarse (correcciones de la auditoría)

- **Filtro "Buscar placa / usuario"** del historial (HU-12 solo define zona, fechas, tipo). Eliminar.
- **Rol "Administrador(a)"** en historial/reportes → el actor correcto es **Responsable administrativo**.
- **Código de prueba "Docente · vigente"** (fuera del supuesto de usuario principal). Reemplazar por alumno.
- **Ítem de navegación "Panel"** (no existe HU de dashboard).
- **KPIs de ocupación dentro del historial** → pertenecen a la pantalla de **Reportes** (F11), no al historial (F10).
- **Sidebar mezclado** ("Zonas"/"Usuarios" son del Administrador): la navegación del Responsable es solo **Historial · Reportes**.

### 8.5 Pantallas nuevas que el prototipo no tenía (crear desde cero)

F02/F03 (panel CRUD de zonas), F06 (estados "Rechazado" de validación con paso 3 bloqueado), F08/F09 (gestión de usuarios y vehículos), F11 (reportes de ocupación con ranking).

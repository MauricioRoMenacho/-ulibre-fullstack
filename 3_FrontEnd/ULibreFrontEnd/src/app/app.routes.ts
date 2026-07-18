import { Routes } from '@angular/router';

// Acceso directo por actor. Sin login ni selector funcional de roles.
export const routes: Routes = [
  { path: 'disponibilidad', loadComponent: () => import('./features/disponibilidad/disponibilidad.component').then(m => m.DisponibilidadComponent) },

  { path: 'operador/validacion', loadComponent: () => import('./features/operador/validacion/validacion.component').then(m => m.ValidacionComponent) },
  { path: 'operador/movimiento', loadComponent: () => import('./features/operador/movimiento/movimiento.component').then(m => m.MovimientoComponent) },

  { path: 'admin/zonas', loadComponent: () => import('./features/admin/zonas/zonas.component').then(m => m.ZonasComponent) },
  { path: 'admin/zonas/nueva', loadComponent: () => import('./features/admin/zonas/zona-form/zona-form.component').then(m => m.ZonaFormComponent) },
  { path: 'admin/zonas/editar/:id', loadComponent: () => import('./features/admin/zonas/zona-form/zona-form.component').then(m => m.ZonaFormComponent) },

  { path: 'admin/usuarios', loadComponent: () => import('./features/admin/usuarios/usuarios.component').then(m => m.UsuariosComponent) },
  { path: 'admin/usuarios/nuevo', loadComponent: () => import('./features/admin/usuarios/usuario-form/usuario-form.component').then(m => m.UsuarioFormComponent) },
  { path: 'admin/usuarios/editar/:id', loadComponent: () => import('./features/admin/usuarios/usuario-form/usuario-form.component').then(m => m.UsuarioFormComponent) },

  { path: 'reportes/historial', loadComponent: () => import('./features/reportes/historial/historial.component').then(m => m.HistorialComponent) },
  { path: 'reportes/ocupacion', loadComponent: () => import('./features/reportes/ocupacion/ocupacion.component').then(m => m.OcupacionComponent) },

  { path: '', redirectTo: 'disponibilidad', pathMatch: 'full' },
  { path: '**', redirectTo: 'disponibilidad' }
];

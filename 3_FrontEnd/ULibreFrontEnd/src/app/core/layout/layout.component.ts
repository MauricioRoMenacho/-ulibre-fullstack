import { Component } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header style="background:var(--azul);color:#fff;padding:14px 20px;display:flex;align-items:center;gap:14px;">
      <span style="font-weight:800;font-size:20px;color:var(--naranja);">U</span>
      <strong style="font-size:18px;">ULibre</strong>
      <span style="opacity:.8;font-size:13px;">Disponibilidad de estacionamiento universitario</span>
    </header>
    <nav style="background:var(--azul-claro);padding:8px 20px;display:flex;gap:6px;flex-wrap:wrap;">
      <a routerLink="/disponibilidad" routerLinkActive="activo" [class]="css">Consulta pública</a>
      <a routerLink="/operador/validacion" routerLinkActive="activo" [class]="css">Operador · Validación</a>
      <a routerLink="/operador/movimiento" routerLinkActive="activo" [class]="css">Operador · Movimiento</a>
      <a routerLink="/admin/zonas" routerLinkActive="activo" [class]="css">Admin · Zonas</a>
      <a routerLink="/admin/usuarios" routerLinkActive="activo" [class]="css">Admin · Usuarios</a>
      <a routerLink="/reportes/historial" routerLinkActive="activo" [class]="css">Responsable · Historial</a>
      <a routerLink="/reportes/ocupacion" routerLinkActive="activo" [class]="css">Responsable · Reportes</a>
    </nav>
    <main class="contenedor">
      <router-outlet></router-outlet>
    </main>
  `,
  styles: [`
    a { color:#dbe4f3; padding:6px 12px; border-radius:6px; font-size:13px; }
    a.activo { background:var(--naranja); color:#fff; }
  `]
})
export class LayoutComponent {
  css = '';
}

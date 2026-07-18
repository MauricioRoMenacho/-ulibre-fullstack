import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ZonasService } from '../../../core/services/zonas.service';
import { Zona } from '../../../core/models/models';

@Component({
  selector: 'app-zonas',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div style="display:flex;justify-content:space-between;align-items:center;">
      <h2>Zonas de estacionamiento — Administrador</h2>
      <a class="btn btn-primary" routerLink="/admin/zonas/nueva">Registrar zona</a>
    </div>

    <div class="card">
      @if (cargando) { <p class="vacio">Cargando…</p> }
      @if (error) { <div class="alerta alerta-error">{{ error }}</div> }
      @if (ok) { <div class="alerta alerta-ok">{{ ok }}</div> }
      @if (!cargando && zonas.length === 0) { <p class="vacio">No hay zonas registradas</p> }

      @if (zonas.length > 0) {
        <table>
          <thead><tr><th>Nombre</th><th>Capacidad</th><th>Ocupación</th><th>Estado</th><th>Acciones</th></tr></thead>
          <tbody>
            @for (z of zonas; track z.idZona) {
              <tr>
                <td><strong>{{ z.nombre }}</strong></td>
                <td>{{ z.capacidadTotal }}</td>
                <td>{{ z.ocupacionActual }}</td>
                <td>
                  <span class="badge" [class.badge-ok]="z.estado === 'activo'" [class.badge-no]="z.estado === 'inactivo'">{{ z.estado }}</span>
                </td>
                <td>
                  <a class="btn btn-outline" [routerLink]="['/admin/zonas/editar', z.idZona]">Editar</a>
                  @if (z.estado === 'activo') {
                    <button class="btn btn-outline" style="margin-left:6px;" (click)="desactivar(z)">Desactivar</button>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      }
    </div>
  `
})
export class ZonasComponent implements OnInit {
  private svc = inject(ZonasService);
  zonas: Zona[] = [];
  cargando = true;
  error = '';
  ok = '';

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.cargando = true; this.error = '';
    this.svc.listar().subscribe({
      next: (z) => { this.zonas = z; this.cargando = false; },
      error: (e: any) => { this.error = e?.error?.error ?? 'Error al listar zonas'; this.cargando = false; }
    });
  }

  desactivar(z: Zona): void {
    if (!confirm(`¿Desactivar la zona ${z.nombre}?`)) { return; }
    this.svc.desactivar(z.idZona).subscribe({
      next: () => { this.ok = 'Zona desactivada'; this.cargar(); },
      error: (e: any) => { this.error = e?.error?.error ?? 'Error al desactivar'; }
    });
  }
}

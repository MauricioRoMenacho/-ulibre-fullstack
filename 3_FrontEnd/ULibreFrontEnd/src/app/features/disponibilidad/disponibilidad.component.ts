import { Component, OnInit, inject } from '@angular/core';
import { DisponibilidadService } from '../../core/services/disponibilidad.service';
import { DisponibilidadZona } from '../../core/models/models';

@Component({
  selector: 'app-disponibilidad',
  standalone: true,
  template: `
    <div class="telefono">
      <div style="background:var(--azul);color:#fff;padding:14px;">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong>Disponibilidad</strong>
          <span class="badge badge-info">Vista pública</span>
        </div>
        <small style="opacity:.8;">Sin iniciar sesión</small>
      </div>
      <div style="padding:14px;background:#fff;">
        @if (cargando) { <p class="vacio">Cargando…</p> }
        @if (error) { <div class="alerta alerta-error">{{ error }}</div> }
        @if (!cargando && !error && zonas.length === 0) { <p class="vacio">No hay zonas activas</p> }

        @for (z of zonas; track z.idZona) {
          <div class="card" style="margin-bottom:10px;">
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <strong>{{ z.nombre }}</strong>
              @if (z.estadoDisponibilidad === 'Disponible') {
                <span class="badge badge-ok">Disponible</span>
              } @else {
                <span class="badge badge-no">No disponible</span>
              }
            </div>
            <p style="margin:8px 0 4px;color:var(--texto-suave);font-size:13px;">
              {{ z.espaciosDisponibles }} espacios libres de {{ z.capacidadTotal }}
            </p>
            <div class="barra"><span [style.width.%]="porcentaje(z)"></span></div>
          </div>
        }

        <button class="btn btn-primary" style="width:100%;margin-top:8px;" (click)="cargar()">Actualizar consulta</button>
        <p style="text-align:center;color:var(--texto-suave);font-size:12px;margin-top:8px;">Actualizado: {{ hora }}</p>
      </div>
    </div>
  `
})
export class DisponibilidadComponent implements OnInit {
  private svc = inject(DisponibilidadService);
  zonas: DisponibilidadZona[] = [];
  cargando = true;
  error = '';
  hora = '';

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.cargando = true;
    this.error = '';
    this.svc.consultar().subscribe({
      next: (d) => { this.zonas = d; this.cargando = false; this.hora = new Date().toLocaleTimeString(); },
      error: (e: any) => { this.error = e?.error?.error ?? 'Error al consultar la disponibilidad'; this.cargando = false; }
    });
  }

  porcentaje(z: DisponibilidadZona): number {
    return z.capacidadTotal ? Math.round((z.ocupacionActual / z.capacidadTotal) * 100) : 0;
  }
}

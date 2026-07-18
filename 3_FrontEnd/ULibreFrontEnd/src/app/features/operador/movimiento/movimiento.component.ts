import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { DisponibilidadService } from '../../../core/services/disponibilidad.service';
import { MovimientosService } from '../../../core/services/movimientos.service';
import { DisponibilidadZona } from '../../../core/models/models';

@Component({
  selector: 'app-movimiento',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Registro de movimiento — Operador</h2>
    <div class="card">
      <div class="fila">
        <div style="flex:1;"><label>Carné</label><input [(ngModel)]="carne" placeholder="20235131" /></div>
        <div style="flex:1;"><label>Placa</label><input [(ngModel)]="placa" placeholder="ABC-123" /></div>
      </div>

      <label>Zona</label>
      <div class="chips">
        @for (z of zonas; track z.idZona) {
          <div class="chip" [class.activo]="zonaSel?.idZona === z.idZona" (click)="seleccionar(z)">{{ z.nombre }}</div>
        }
      </div>

      @if (zonaSel) {
        <div class="card" style="margin-top:14px;background:#f7f9fc;">
          <div style="display:flex;justify-content:space-between;">
            <strong>{{ zonaSel.nombre }}</strong>
            <span class="badge" [class.badge-ok]="zonaSel.espaciosDisponibles > 0" [class.badge-no]="zonaSel.espaciosDisponibles === 0">
              {{ zonaSel.estadoDisponibilidad }}
            </span>
          </div>
          <p style="color:var(--texto-suave);font-size:13px;">
            Ocupación {{ zonaSel.ocupacionActual }} / {{ zonaSel.capacidadTotal }} · {{ zonaSel.espaciosDisponibles }} libres
          </p>
          <div class="barra"><span [style.width.%]="porcentaje(zonaSel)"></span></div>

          <div style="margin-top:14px;display:flex;gap:8px;">
            <button class="btn btn-primary" [disabled]="!puedeIngresar()" (click)="registrar('INGRESO')">Registrar Ingreso</button>
            <button class="btn btn-secondary" [disabled]="!puedeSalir()" (click)="registrar('SALIDA')">Registrar Salida</button>
          </div>
          @if (zonaSel.espaciosDisponibles === 0) { <p class="error-text">Zona No disponible: ingreso deshabilitado</p> }
          @if (zonaSel.ocupacionActual === 0) { <p class="error-text">Sin ocupación: salida deshabilitada</p> }
        </div>
      }

      @if (ok) { <div class="alerta alerta-ok">{{ ok }}</div> }
      @if (error) { <div class="alerta alerta-error">{{ error }}</div> }
    </div>
  `
})
export class MovimientoComponent implements OnInit {
  private dispo = inject(DisponibilidadService);
  private movs = inject(MovimientosService);
  private route = inject(ActivatedRoute);

  zonas: DisponibilidadZona[] = [];
  zonaSel: DisponibilidadZona | null = null;
  carne = '';
  placa = '';
  ok = '';
  error = '';

  ngOnInit(): void {
    const q = this.route.snapshot.queryParamMap;
    this.carne = q.get('carne') ?? '';
    this.placa = q.get('placa') ?? '';
    this.cargarZonas();
  }

  cargarZonas(): void {
    this.dispo.consultar().subscribe({
      next: (d) => {
        this.zonas = d;
        if (this.zonaSel) { this.zonaSel = d.find(z => z.idZona === this.zonaSel!.idZona) ?? null; }
      },
      error: (e: any) => { this.error = e?.error?.error ?? 'Error al cargar zonas'; }
    });
  }

  seleccionar(z: DisponibilidadZona): void { this.zonaSel = z; this.ok = ''; this.error = ''; }
  porcentaje(z: DisponibilidadZona): number { return z.capacidadTotal ? Math.round((z.ocupacionActual / z.capacidadTotal) * 100) : 0; }
  puedeIngresar(): boolean { return !!this.zonaSel && this.zonaSel.espaciosDisponibles > 0 && !!this.carne && !!this.placa; }
  puedeSalir(): boolean { return !!this.zonaSel && this.zonaSel.ocupacionActual > 0 && !!this.carne && !!this.placa; }

  registrar(tipo: 'INGRESO' | 'SALIDA'): void {
    if (!this.zonaSel) { return; }
    this.ok = ''; this.error = '';
    this.movs.registrar({ tipo, idZona: this.zonaSel.idZona, carne: this.carne.trim(), placa: this.placa.trim() }).subscribe({
      next: (m) => {
        this.ok = `${tipo === 'INGRESO' ? 'Ingreso' : 'Salida'} registrado — ocupación actualizada a ${m.ocupacionActual} (${m.estadoDisponibilidad})`;
        this.cargarZonas();
      },
      error: (e: any) => { this.error = e?.error?.error ?? 'No se pudo registrar el movimiento'; }
    });
  }
}

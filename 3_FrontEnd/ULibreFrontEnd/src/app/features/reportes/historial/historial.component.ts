import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MovimientosService } from '../../../core/services/movimientos.service';
import { ZonasService } from '../../../core/services/zonas.service';
import { Movimiento, Zona } from '../../../core/models/models';

@Component({
  selector: 'app-historial',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Historial de movimientos — Responsable administrativo</h2>

    <div class="card">
      <div class="fila">
        <div><label>Zona</label>
          <select [(ngModel)]="fZona">
            <option [ngValue]="undefined">Todas</option>
            @for (z of zonas; track z.idZona) { <option [ngValue]="z.idZona">{{ z.nombre }}</option> }
          </select>
        </div>
        <div><label>Desde</label><input type="date" [(ngModel)]="fInicio" /></div>
        <div><label>Hasta</label><input type="date" [(ngModel)]="fFin" /></div>
        <div><label>Tipo</label>
          <select [(ngModel)]="fTipo">
            <option [ngValue]="undefined">Todos</option>
            <option value="INGRESO">Ingreso</option>
            <option value="SALIDA">Salida</option>
          </select>
        </div>
        <button class="btn btn-secondary" (click)="cargar()">Filtrar</button>
        <button class="btn btn-outline" (click)="limpiar()">Limpiar</button>
      </div>
    </div>

    <div class="card">
      @if (cargando) { <p class="vacio">Cargando…</p> }
      @if (error) { <div class="alerta alerta-error">{{ error }}</div> }
      @if (!cargando && !error && movimientos.length === 0) { <p class="vacio">No hay movimientos registrados</p> }

      @if (movimientos.length > 0) {
        <table>
          <thead><tr><th>Zona</th><th>Tipo</th><th>Placa</th><th>Usuario</th><th>Fecha y hora</th></tr></thead>
          <tbody>
            @for (m of movimientos; track m.idMovimiento) {
              <tr>
                <td>{{ m.nombreZona }}</td>
                <td><span class="badge" [class.badge-ok]="m.tipoMovimiento === 'INGRESO'" [class.badge-no]="m.tipoMovimiento === 'SALIDA'">{{ m.tipoMovimiento }}</span></td>
                <td class="mono">{{ m.placa }}</td>
                <td>{{ m.nombreUsuario }}</td>
                <td>{{ (m.fechaHora ?? '').replace('T', ' ') }}</td>
              </tr>
            }
          </tbody>
        </table>
      }
    </div>
  `
})
export class HistorialComponent implements OnInit {
  private movs = inject(MovimientosService);
  private zonasSvc = inject(ZonasService);

  zonas: Zona[] = [];
  movimientos: Movimiento[] = [];
  fZona?: number;
  fInicio?: string;
  fFin?: string;
  fTipo?: string;
  cargando = true;
  error = '';

  ngOnInit(): void {
    this.zonasSvc.listar().subscribe({ next: (z) => this.zonas = z, error: () => {} });
    this.cargar();
  }

  cargar(): void {
    this.cargando = true; this.error = '';
    this.movs.historial({ zona: this.fZona, fechaInicio: this.fInicio, fechaFin: this.fFin, tipo: this.fTipo }).subscribe({
      next: (m) => { this.movimientos = m; this.cargando = false; },
      error: (e: any) => { this.movimientos = []; this.error = e?.error?.error ?? 'Error al consultar el historial'; this.cargando = false; }
    });
  }

  limpiar(): void { this.fZona = undefined; this.fInicio = undefined; this.fFin = undefined; this.fTipo = undefined; this.cargar(); }
}

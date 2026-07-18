import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ReportesService } from '../../../core/services/reportes.service';
import { ReporteOcupacion } from '../../../core/models/models';

@Component({
  selector: 'app-ocupacion',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Reportes de ocupación — Responsable administrativo</h2>

    <div class="card">
      <div class="fila">
        <div><label>Desde</label><input type="date" [(ngModel)]="fInicio" /></div>
        <div><label>Hasta</label><input type="date" [(ngModel)]="fFin" /></div>
        <button class="btn btn-primary" (click)="generar()">Generar reporte</button>
      </div>
      @if (error) { <div class="alerta alerta-error">{{ error }}</div> }
    </div>

    @if (reporte) {
      <div class="card">
        <h3>Ocupación por zona</h3>
        <table>
          <thead><tr><th>Zona</th><th>Ingresos</th><th>Salidas</th><th>Total</th></tr></thead>
          <tbody>
            @for (z of reporte.porZona; track z.nombreZona) {
              <tr><td>{{ z.nombreZona }}</td><td>{{ z.ingresos }}</td><td>{{ z.salidas }}</td><td><strong>{{ z.totalMovimientos }}</strong></td></tr>
            }
          </tbody>
        </table>
      </div>

      <div class="card">
        <h3>Ranking de zonas con mayor demanda</h3>
        @for (r of reporte.ranking; track r.nombreZona; let i = $index) {
          <div style="display:flex;align-items:center;gap:10px;margin-bottom:8px;">
            <span class="badge badge-info">#{{ i + 1 }}</span>
            <strong style="width:60px;">{{ r.nombreZona }}</strong>
            <div class="barra" style="flex:1;"><span [style.width.%]="ancho(r.totalMovimientos)"></span></div>
            <span class="mono">{{ r.totalMovimientos }}</span>
          </div>
        }
      </div>
    }
  `
})
export class OcupacionComponent {
  private svc = inject(ReportesService);
  fInicio?: string;
  fFin?: string;
  reporte: ReporteOcupacion | null = null;
  error = '';

  generar(): void {
    this.error = ''; this.reporte = null;
    this.svc.ocupacion(this.fInicio, this.fFin).subscribe({
      next: (r) => this.reporte = r,
      error: (e: any) => { this.error = e?.error?.error ?? 'No se pudo generar el reporte'; }
    });
  }

  ancho(total: number): number {
    if (!this.reporte || this.reporte.ranking.length === 0) { return 0; }
    const max = this.reporte.ranking[0].totalMovimientos || 1;
    return Math.round((total / max) * 100);
  }
}

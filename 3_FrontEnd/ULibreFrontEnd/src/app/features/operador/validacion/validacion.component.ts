import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ValidacionService } from '../../../core/services/validacion.service';
import { ValidacionResponse, Vehiculo } from '../../../core/models/models';

@Component({
  selector: 'app-validacion',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <h2>Validación de acceso — Operador</h2>
    <div class="stepper">
      <div class="paso" [class.activo]="paso === 1">1 · Lectura de carné</div>
      <div class="paso" [class.activo]="paso === 2">2 · Validación</div>
      <div class="paso" [class.activo]="paso === 3">3 · Registro</div>
    </div>

    @if (paso === 1) {
      <div class="card">
        <p style="color:var(--texto-suave);font-size:13px;">Simulación digital de la lectora física (sin hardware).</p>
        <label>Código de alumno / carné</label>
        <input [(ngModel)]="carne" placeholder="Ej. 20235131" />
        <div style="margin-top:14px;">
          <button class="btn btn-primary" [disabled]="!carne || cargando" (click)="validarUsuario()">Validar usuario</button>
        </div>
        <p style="font-size:12px;color:var(--texto-suave);margin-top:10px;">
          Códigos de prueba: 20235131 (vigente) · 20234862 (vigente) · 20201848 (no vigente) · 99999999 (no registrado)
        </p>
        @if (error) { <div class="alerta alerta-error">{{ error }}</div> }
      </div>
    }

    @if (paso === 2 && resp) {
      <div class="card">
        @if (resp.usuario) {
          <div style="display:flex;justify-content:space-between;">
            <div>
              <strong>{{ resp.usuario.nombreCompleto }}</strong>
              <div class="mono" style="color:var(--texto-suave);">{{ resp.usuario.carne }}</div>
            </div>
            <span class="badge" [class.badge-ok]="resp.usuarioValido" [class.badge-no]="!resp.usuarioValido">
              {{ resp.usuarioValido ? 'Vigente' : 'No vigente' }}
            </span>
          </div>
          <label>Vehículo presentado</label>
          <select [(ngModel)]="placa">
            <option value="">— Seleccione la placa —</option>
            @for (v of resp.vehiculos; track v.idVehiculo) {
              <option [value]="v.placa">{{ v.placa }} · {{ v.marcaModelo }} ({{ v.estado }})</option>
            }
          </select>
          <div style="margin-top:14px;display:flex;gap:8px;">
            <button class="btn btn-primary" [disabled]="!placa || cargando" (click)="validarVehiculo()">Validar vehículo</button>
            <button class="btn btn-outline" (click)="reiniciar()">Volver a leer</button>
          </div>
        }
        @if (rechazo) { <div class="alerta alerta-error">{{ rechazo }} · el registro queda bloqueado</div> }
      </div>
    }

    @if (paso === 3 && resp?.aprobado) {
      <div class="card">
        <div class="alerta alerta-ok">Validación aprobada — habilitado el registro de movimiento</div>
        <p><strong>{{ resp?.usuario?.nombreCompleto }}</strong> · <span class="mono">{{ placa }}</span></p>
        <a class="btn btn-primary" [routerLink]="['/operador/movimiento']" [queryParams]="{ carne: carne, placa: placa }">Ir a registrar movimiento</a>
        <button class="btn btn-outline" style="margin-left:8px;" (click)="reiniciar()">Nueva validación</button>
      </div>
    }
  `
})
export class ValidacionComponent {
  private svc = inject(ValidacionService);
  paso = 1;
  carne = '';
  placa = '';
  cargando = false;
  error = '';
  rechazo = '';
  resp: ValidacionResponse | null = null;

  validarUsuario(): void {
    this.cargando = true; this.error = ''; this.rechazo = '';
    this.svc.validar(this.carne.trim(), '').subscribe({
      next: (r) => {
        this.cargando = false;
        this.resp = r;
        if (!r.usuarioValido) { this.rechazo = r.motivo; this.paso = 2; return; }
        this.paso = 2;
      },
      error: (e: any) => { this.cargando = false; this.error = e?.error?.error ?? 'Error al validar'; }
    });
  }

  validarVehiculo(): void {
    this.cargando = true; this.rechazo = '';
    this.svc.validar(this.carne.trim(), this.placa.trim()).subscribe({
      next: (r) => {
        this.cargando = false;
        this.resp = r;
        if (r.aprobado) { this.paso = 3; } else { this.rechazo = r.motivo; }
      },
      error: (e: any) => { this.cargando = false; this.rechazo = e?.error?.error ?? 'Error al validar'; }
    });
  }

  reiniciar(): void {
    this.paso = 1; this.placa = ''; this.resp = null; this.rechazo = ''; this.error = '';
  }
}

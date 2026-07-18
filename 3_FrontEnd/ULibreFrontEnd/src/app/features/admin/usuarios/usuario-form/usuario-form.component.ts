import { Component, OnInit, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators, FormArray, FormGroup } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { UsuariosService } from '../../../../core/services/usuarios.service';
import { UsuarioPrueba, Vehiculo } from '../../../../core/models/models';

@Component({
  selector: 'app-usuario-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <h2>{{ idUsuario ? 'Editar' : 'Registrar' }} usuario — Administrador</h2>
    <div class="card">
      <form [formGroup]="form" (ngSubmit)="guardar()">
        <label>Carné</label>
        <input formControlName="carne" placeholder="20235131" />
        @if (form.controls.carne.touched && form.controls.carne.invalid) { <div class="error-text">El carné es obligatorio</div> }

        <label>Nombre completo</label>
        <input formControlName="nombreCompleto" />
        @if (form.controls.nombreCompleto.touched && form.controls.nombreCompleto.invalid) { <div class="error-text">El nombre es obligatorio</div> }

        <label>Fecha de vigencia</label>
        <input type="date" formControlName="fechaVigencia" />
        @if (form.controls.fechaVigencia.touched && form.controls.fechaVigencia.invalid) { <div class="error-text">La vigencia es obligatoria</div> }

        @if (!idUsuario) {
          <h3 style="margin-top:18px;">Vehículos</h3>
          <div formArrayName="vehiculos">
            @for (v of vehiculos.controls; track $index) {
              <div [formGroupName]="$index" class="fila" style="margin-bottom:8px;">
                <div style="flex:1;"><label>Placa</label><input formControlName="placa" placeholder="ABC-123" /></div>
                <div style="flex:1;"><label>Marca / modelo</label><input formControlName="marcaModelo" /></div>
                <button type="button" class="btn btn-outline" (click)="quitarVehiculo($index)">Quitar</button>
              </div>
            }
          </div>
          <button type="button" class="btn btn-outline" (click)="agregarVehiculo()">+ Agregar vehículo</button>
        }

        <div style="margin-top:16px;display:flex;gap:8px;">
          <button class="btn btn-primary" type="submit" [disabled]="form.invalid || guardando">Guardar</button>
          <a class="btn btn-outline" routerLink="/admin/usuarios">Cancelar</a>
        </div>

        @if (ok) { <div class="alerta alerta-ok">{{ ok }}</div> }
        @if (error) { <div class="alerta alerta-error">{{ error }}</div> }
      </form>
    </div>
  `
})
export class UsuarioFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private svc = inject(UsuariosService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  idUsuario: number | null = null;
  guardando = false;
  ok = '';
  error = '';

  form = this.fb.nonNullable.group({
    carne: ['', Validators.required],
    nombreCompleto: ['', Validators.required],
    fechaVigencia: ['', Validators.required],
    estado: ['activo'],
    vehiculos: this.fb.array<FormGroup>([])
  });

  get vehiculos(): FormArray { return this.form.get('vehiculos') as FormArray; }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.idUsuario = Number(id);
      this.svc.obtener(this.idUsuario).subscribe({
        next: (u) => this.form.patchValue({
          carne: u.carne, nombreCompleto: u.nombreCompleto,
          fechaVigencia: (u.fechaVigencia ?? '').substring(0, 10), estado: u.estado ?? 'activo'
        }),
        error: (e: any) => { this.error = e?.error?.error ?? 'No se pudo cargar el usuario'; }
      });
    }
  }

  agregarVehiculo(): void {
    this.vehiculos.push(this.fb.group({ placa: ['', Validators.required], marcaModelo: [''] }));
  }
  quitarVehiculo(i: number): void { this.vehiculos.removeAt(i); }

  guardar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.guardando = true; this.ok = ''; this.error = '';
    const raw = this.form.getRawValue();
    const payload: UsuarioPrueba = {
      carne: raw.carne, nombreCompleto: raw.nombreCompleto, fechaVigencia: raw.fechaVigencia,
      estado: raw.estado as 'activo' | 'inactivo',
      vehiculos: (raw.vehiculos as Vehiculo[]) ?? []
    };
    const obs = this.idUsuario ? this.svc.actualizar(this.idUsuario, payload) : this.svc.registrar(payload);
    obs.subscribe({
      next: () => { this.guardando = false; this.router.navigate(['/admin/usuarios']); },
      error: (e: any) => { this.guardando = false; this.error = e?.error?.error ?? 'No se pudo guardar el usuario'; }
    });
  }
}

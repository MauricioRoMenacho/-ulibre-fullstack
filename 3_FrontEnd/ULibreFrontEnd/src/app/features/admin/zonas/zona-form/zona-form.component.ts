import { Component, OnInit, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ZonasService } from '../../../../core/services/zonas.service';

@Component({
  selector: 'app-zona-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <h2>{{ idZona ? 'Editar' : 'Registrar' }} zona — Administrador</h2>
    <div class="card">
      <form [formGroup]="form" (ngSubmit)="guardar()">
        <label>Nombre</label>
        <input formControlName="nombre" placeholder="Ej. S4" />
        @if (form.controls.nombre.touched && form.controls.nombre.invalid) {
          <div class="error-text">El nombre es obligatorio</div>
        }

        <label>Capacidad total</label>
        <input type="number" formControlName="capacidadTotal" />
        @if (form.controls.capacidadTotal.touched && form.controls.capacidadTotal.invalid) {
          <div class="error-text">La capacidad total debe ser mayor que cero</div>
        }

        <div style="margin-top:16px;display:flex;gap:8px;">
          <button class="btn btn-primary" type="submit" [disabled]="form.invalid || guardando">Guardar</button>
          <a class="btn btn-outline" routerLink="/admin/zonas">Cancelar</a>
        </div>

        @if (ok) { <div class="alerta alerta-ok">{{ ok }}</div> }
        @if (error) { <div class="alerta alerta-error">{{ error }}</div> }
      </form>
    </div>
  `
})
export class ZonaFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private svc = inject(ZonasService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  idZona: number | null = null;
  guardando = false;
  ok = '';
  error = '';

  form = this.fb.nonNullable.group({
    nombre: ['', Validators.required],
    capacidadTotal: [0, [Validators.required, Validators.min(1)]]
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.idZona = Number(id);
      this.svc.obtener(this.idZona).subscribe({
        next: (z) => this.form.patchValue({ nombre: z.nombre, capacidadTotal: z.capacidadTotal }),
        error: (e: any) => { this.error = e?.error?.error ?? 'No se pudo cargar la zona'; }
      });
    }
  }

  guardar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.guardando = true; this.ok = ''; this.error = '';
    const valor = this.form.getRawValue();
    const obs = this.idZona ? this.svc.actualizar(this.idZona, valor) : this.svc.registrar(valor);
    obs.subscribe({
      next: () => { this.guardando = false; this.router.navigate(['/admin/zonas']); },
      error: (e: any) => { this.guardando = false; this.error = e?.error?.error ?? 'No se pudo guardar la zona'; }
    });
  }
}

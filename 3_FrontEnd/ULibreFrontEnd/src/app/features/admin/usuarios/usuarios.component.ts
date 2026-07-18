import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UsuariosService } from '../../../core/services/usuarios.service';
import { UsuarioPrueba } from '../../../core/models/models';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div style="display:flex;justify-content:space-between;align-items:center;">
      <h2>Usuarios y vehículos — Administrador</h2>
      <a class="btn btn-primary" routerLink="/admin/usuarios/nuevo">Registrar usuario</a>
    </div>

    <div class="card">
      <div class="fila">
        <div style="flex:1;"><label>Filtrar por carné o nombre</label><input [(ngModel)]="filtro" (keyup.enter)="cargar()" /></div>
        <button class="btn btn-secondary" (click)="cargar()">Buscar</button>
        <button class="btn btn-outline" (click)="limpiar()">Limpiar</button>
      </div>
    </div>

    <div class="card">
      @if (cargando) { <p class="vacio">Cargando…</p> }
      @if (error) { <div class="alerta alerta-error">{{ error }}</div> }
      @if (!cargando && usuarios.length === 0) { <p class="vacio">No hay usuarios registrados</p> }

      @if (usuarios.length > 0) {
        <table>
          <thead><tr><th>Carné</th><th>Nombre</th><th>Vigencia</th><th>Estado</th><th>Vehículos</th><th></th></tr></thead>
          <tbody>
            @for (u of usuarios; track u.idUsuario) {
              <tr>
                <td class="mono">{{ u.carne }}</td>
                <td>{{ u.nombreCompleto }}</td>
                <td>{{ u.fechaVigencia }}</td>
                <td><span class="badge" [class.badge-ok]="u.estado === 'activo'" [class.badge-no]="u.estado === 'inactivo'">{{ u.estado }}</span></td>
                <td>
                  @for (v of u.vehiculos; track v.idVehiculo) { <span class="badge badge-info mono" style="margin-right:4px;">{{ v.placa }}</span> }
                </td>
                <td>
                  <a class="btn btn-outline" [routerLink]="['/admin/usuarios/editar', u.idUsuario]">Editar</a>
                  @if (u.estado === 'activo') { <button class="btn btn-outline" style="margin-left:6px;" (click)="desactivar(u)">Desactivar</button> }
                </td>
              </tr>
            }
          </tbody>
        </table>
      }
    </div>
  `
})
export class UsuariosComponent implements OnInit {
  private svc = inject(UsuariosService);
  usuarios: UsuarioPrueba[] = [];
  filtro = '';
  cargando = true;
  error = '';

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.cargando = true; this.error = '';
    this.svc.listar(this.filtro).subscribe({
      next: (u) => { this.usuarios = u; this.cargando = false; },
      error: (e: any) => { this.error = e?.error?.error ?? 'Error al listar usuarios'; this.cargando = false; }
    });
  }

  limpiar(): void { this.filtro = ''; this.cargar(); }

  desactivar(u: UsuarioPrueba): void {
    if (!u.idUsuario || !confirm(`¿Desactivar a ${u.nombreCompleto}?`)) { return; }
    this.svc.desactivar(u.idUsuario).subscribe({
      next: () => this.cargar(),
      error: (e: any) => { this.error = e?.error?.error ?? 'Error al desactivar'; }
    });
  }
}

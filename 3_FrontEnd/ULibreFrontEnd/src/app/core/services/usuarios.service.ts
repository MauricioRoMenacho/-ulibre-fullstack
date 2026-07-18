import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { API_RESOURCES } from '../constants/api-endpoints';
import { UsuarioPrueba } from '../models/models';

@Injectable({ providedIn: 'root' })
export class UsuariosService {
  private http = inject(HttpClient);
  private readonly API = `${environment.apiBaseUrl}${environment.apiPrefix}${API_RESOURCES.usuarios}`;

  listar(filtro?: string): Observable<UsuarioPrueba[]> {
    let params = new HttpParams();
    if (filtro) { params = params.set('filtro', filtro); }
    return this.http.get<UsuarioPrueba[]>(this.API, { params });
  }
  obtener(id: number): Observable<UsuarioPrueba> { return this.http.get<UsuarioPrueba>(`${this.API}/${id}`); }
  registrar(u: UsuarioPrueba): Observable<unknown> { return this.http.post(this.API, u); }
  actualizar(id: number, u: UsuarioPrueba): Observable<unknown> { return this.http.put(`${this.API}/${id}`, u); }
  desactivar(id: number): Observable<unknown> { return this.http.delete(`${this.API}/${id}`); }
}

import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { API_RESOURCES } from '../constants/api-endpoints';
import { Zona } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ZonasService {
  private http = inject(HttpClient);
  private readonly API = `${environment.apiBaseUrl}${environment.apiPrefix}${API_RESOURCES.zonas}`;

  listar(): Observable<Zona[]> { return this.http.get<Zona[]>(this.API); }
  obtener(id: number): Observable<Zona> { return this.http.get<Zona>(`${this.API}/${id}`); }
  registrar(z: { nombre: string; capacidadTotal: number }): Observable<Zona> { return this.http.post<Zona>(this.API, z); }
  actualizar(id: number, z: { nombre: string; capacidadTotal: number }): Observable<unknown> { return this.http.put(`${this.API}/${id}`, z); }
  desactivar(id: number): Observable<unknown> { return this.http.delete(`${this.API}/${id}`); }
}

import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { API_RESOURCES } from '../constants/api-endpoints';
import { Vehiculo } from '../models/models';

@Injectable({ providedIn: 'root' })
export class VehiculosService {
  private http = inject(HttpClient);
  private readonly API = `${environment.apiBaseUrl}${environment.apiPrefix}${API_RESOURCES.vehiculos}`;

  listar(filtro?: string): Observable<Vehiculo[]> {
    let params = new HttpParams();
    if (filtro) { params = params.set('filtro', filtro); }
    return this.http.get<Vehiculo[]>(this.API, { params });
  }
  registrar(v: Vehiculo): Observable<Vehiculo> { return this.http.post<Vehiculo>(this.API, v); }
  actualizar(id: number, v: Vehiculo): Observable<unknown> { return this.http.put(`${this.API}/${id}`, v); }
  desactivar(id: number): Observable<unknown> { return this.http.delete(`${this.API}/${id}`); }
}

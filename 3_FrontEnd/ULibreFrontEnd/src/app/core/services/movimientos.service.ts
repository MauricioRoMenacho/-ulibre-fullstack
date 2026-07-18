import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { API_RESOURCES } from '../constants/api-endpoints';
import { Movimiento } from '../models/models';

export interface FiltroHistorial { zona?: number; fechaInicio?: string; fechaFin?: string; tipo?: string; }

@Injectable({ providedIn: 'root' })
export class MovimientosService {
  private http = inject(HttpClient);
  private readonly API = `${environment.apiBaseUrl}${environment.apiPrefix}${API_RESOURCES.movimientos}`;

  registrar(req: { tipo: string; idZona: number; carne: string; placa: string }): Observable<Movimiento> {
    return this.http.post<Movimiento>(this.API, req);
  }

  historial(f: FiltroHistorial): Observable<Movimiento[]> {
    let params = new HttpParams();
    if (f.zona) { params = params.set('zona', String(f.zona)); }
    if (f.fechaInicio) { params = params.set('fechaInicio', f.fechaInicio); }
    if (f.fechaFin) { params = params.set('fechaFin', f.fechaFin); }
    if (f.tipo) { params = params.set('tipo', f.tipo); }
    return this.http.get<Movimiento[]>(this.API, { params });
  }
}

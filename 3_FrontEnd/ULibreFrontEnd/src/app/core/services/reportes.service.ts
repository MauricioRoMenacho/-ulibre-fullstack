import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { API_RESOURCES } from '../constants/api-endpoints';
import { ReporteOcupacion } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ReportesService {
  private http = inject(HttpClient);
  private readonly API = `${environment.apiBaseUrl}${environment.apiPrefix}${API_RESOURCES.reportes}`;

  ocupacion(fechaInicio?: string, fechaFin?: string): Observable<ReporteOcupacion> {
    let params = new HttpParams();
    if (fechaInicio) { params = params.set('fechaInicio', fechaInicio); }
    if (fechaFin) { params = params.set('fechaFin', fechaFin); }
    return this.http.get<ReporteOcupacion>(`${this.API}/ocupacion`, { params });
  }
}

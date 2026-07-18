import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { API_RESOURCES } from '../constants/api-endpoints';
import { DisponibilidadZona } from '../models/models';

@Injectable({ providedIn: 'root' })
export class DisponibilidadService {
  private http = inject(HttpClient);
  private readonly API = `${environment.apiBaseUrl}${environment.apiPrefix}${API_RESOURCES.disponibilidad}`;

  consultar(): Observable<DisponibilidadZona[]> { return this.http.get<DisponibilidadZona[]>(this.API); }
}

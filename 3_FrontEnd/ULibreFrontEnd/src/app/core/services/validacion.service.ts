import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { API_RESOURCES } from '../constants/api-endpoints';
import { ValidacionResponse } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ValidacionService {
  private http = inject(HttpClient);
  private readonly API = `${environment.apiBaseUrl}${environment.apiPrefix}${API_RESOURCES.validaciones}`;

  validar(carne: string, placa: string): Observable<ValidacionResponse> {
    return this.http.post<ValidacionResponse>(this.API, { carne, placa });
  }
}

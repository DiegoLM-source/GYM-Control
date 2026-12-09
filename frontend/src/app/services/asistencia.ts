import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api-url';

export interface Asistencia { id?: string; socioId: string; nombreSocio: string; fechaHora: string; observacion: string; }
@Injectable({ providedIn: 'root' })
export class AsistenciaService {
  private http = inject(HttpClient);
  private apiUrl = `${API_URL}/asistencias`;
  listar(fecha: string): Observable<Asistencia[]> { return this.http.get<Asistencia[]>(this.apiUrl, { params: new HttpParams().set('fecha', fecha) }); }
  registrar(socioId: string, observacion: string): Observable<Asistencia> { return this.http.post<Asistencia>(this.apiUrl, { socioId, observacion }); }
}

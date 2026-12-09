import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api-url';
export interface Entrenador { id?: string; nombre: string; apellido: string; documento: string; correo: string; telefono: string; especialidad: string; activo: boolean; }
@Injectable({ providedIn: 'root' }) export class EntrenadorService {
  private http = inject(HttpClient); private apiUrl = `${API_URL}/entrenadores`;
  listar(): Observable<Entrenador[]> { return this.http.get<Entrenador[]>(this.apiUrl); }
  crear(datos: Entrenador): Observable<Entrenador> { return this.http.post<Entrenador>(this.apiUrl, datos); }
  actualizar(id: string, datos: Entrenador): Observable<Entrenador> { return this.http.put<Entrenador>(`${this.apiUrl}/${id}`, datos); }
  eliminar(id: string): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
}

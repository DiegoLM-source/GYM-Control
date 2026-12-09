import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api-url';

export interface Socio {
  id?: string;
  nombre: string;
  apellido: string;
  documento: string;
  correo: string;
  telefono: string;
  estado: string;
}

@Injectable({
  providedIn: 'root'
})
export class SocioService {

  private http = inject(HttpClient);

  private apiUrl = `${API_URL}/socios`;

  obtenerSocios(): Observable<Socio[]> {
    return this.http.get<Socio[]>(this.apiUrl);
  }

  obtenerSocio(id: string): Observable<Socio> {
    return this.http.get<Socio>(`${this.apiUrl}/${id}`);
  }

  registrarSocio(socio: Socio): Observable<Socio> {
    return this.http.post<Socio>(this.apiUrl, socio);
  }

  actualizarSocio(id: string, socio: Socio): Observable<Socio> {
    return this.http.put<Socio>(`${this.apiUrl}/${id}`, socio);
  }

  eliminarSocio(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

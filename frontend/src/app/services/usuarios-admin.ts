import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { RolUsuario, Usuario } from './auth';
import { API_URL } from './api-url';

const USUARIOS_URL = `${API_URL}/usuarios`;

@Injectable({ providedIn: 'root' })
export class UsuariosAdminService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(USUARIOS_URL);
  }

  crear(datos: {
    nombre: string;
    correo: string;
    password: string;
    rol: Extract<RolUsuario, 'TRABAJADOR' | 'ADMINISTRADOR'>;
  }): Observable<Usuario> {
    return this.http.post<Usuario>(USUARIOS_URL, datos);
  }

  habilitarCuentaSocio(socioId: string, password: string): Observable<Usuario> {
    return this.http.post<Usuario>(`${USUARIOS_URL}/socios`, { socioId, password });
  }

  cambiarEstado(id: string, activo: boolean): Observable<Usuario> {
    const params = new HttpParams().set('activo', activo);
    return this.http.patch<Usuario>(`${USUARIOS_URL}/${id}/estado`, {}, { params });
  }

  cambiarRol(id: string, rol: RolUsuario): Observable<Usuario> {
    return this.http.patch<Usuario>(`${USUARIOS_URL}/${id}/rol`, { rol });
  }

  restablecerPassword(id: string, password: string): Observable<Usuario> {
    return this.http.patch<Usuario>(`${USUARIOS_URL}/${id}/password`, { password });
  }
}

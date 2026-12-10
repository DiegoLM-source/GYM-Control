import { HttpClient } from '@angular/common/http';
import { inject, Injectable, PLATFORM_ID, signal } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { Observable, catchError, map, of, tap, throwError, timeout } from 'rxjs';
import { API_URL } from './api-url';

export type RolUsuario = 'SOCIO' | 'TRABAJADOR' | 'ADMINISTRADOR';

export interface Usuario {
  id: string;
  nombre: string;
  correo: string;
  rol: RolUsuario;
  socioId?: string;
  activo: boolean;
}

export interface AuthResponse {
  token: string;
  usuario: Usuario;
}

export interface RegistroSocio {
  nombre: string;
  apellido: string;
  documento: string;
  correo: string;
  telefono: string;
  password: string;
}

const TOKEN_KEY = 'gym.access-token';
const USER_KEY = 'gym.current-user';
const LOGIN_TIMEOUT_MS = 90_000;

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly isBrowser = isPlatformBrowser(inject(PLATFORM_ID));
  private readonly currentUserSignal = signal<Usuario | null>(this.readUser());

  readonly currentUser = this.currentUserSignal.asReadonly();

  token(): string | null {
    return this.isBrowser ? sessionStorage.getItem(TOKEN_KEY) : null;
  }

  login(correo: string, password: string): Observable<Usuario> {
    return this.http
      .post<AuthResponse>(`${API_URL}/auth/login`, { correo, password })
      .pipe(
        timeout({ first: LOGIN_TIMEOUT_MS }),
        map((response) => this.saveSession(response)),
      );
  }

  register(datos: RegistroSocio): Observable<Usuario> {
    return this.http
      .post<AuthResponse>(`${API_URL}/auth/registro`, datos)
      .pipe(map((response) => this.saveSession(response)));
  }

  validateSession(): Observable<Usuario | null> {
    if (!this.isBrowser) {
      return of(null);
    }
    if (!this.token()) {
      this.logout();
      return of(null);
    }

    return this.http.get<Usuario>(`${API_URL}/auth/me`).pipe(
      tap((usuario) => {
        this.currentUserSignal.set(usuario);
        sessionStorage.setItem(USER_KEY, JSON.stringify(usuario));
      }),
      map((usuario) => usuario),
      catchError((error: unknown) => {
        if (typeof error === 'object' && error !== null && 'status' in error && error.status === 401) {
          this.logout();
          return of(null);
        }
        return throwError(() => error);
      }),
    );
  }

  refresh(): Observable<Usuario | null> {
    if (!this.token()) {
      return of(null);
    }
    return this.http.post<AuthResponse>(`${API_URL}/auth/refresh`, {}).pipe(
      map((response) => this.saveSession(response)),
      catchError(() => {
        this.logout();
        return of(null);
      }),
    );
  }

  logout(): void {
    if (this.isBrowser) {
      sessionStorage.removeItem(TOKEN_KEY);
      sessionStorage.removeItem(USER_KEY);
    }
    this.currentUserSignal.set(null);
  }

  defaultRoute(): string {
    switch (this.currentUserSignal()?.rol) {
      case 'SOCIO':
        return '/mi-cuenta';
      case 'TRABAJADOR':
        return '/asistencia';
      default:
        return '/dashboard';
    }
  }

  private saveSession(response: AuthResponse): Usuario {
    if (this.isBrowser) {
      sessionStorage.setItem(TOKEN_KEY, response.token);
      sessionStorage.setItem(USER_KEY, JSON.stringify(response.usuario));
    }
    this.currentUserSignal.set(response.usuario);
    return response.usuario;
  }

  private readUser(): Usuario | null {
    if (!this.isBrowser) {
      return null;
    }

    const stored = sessionStorage.getItem(USER_KEY);
    if (!stored) {
      return null;
    }

    try {
      return JSON.parse(stored) as Usuario;
    } catch {
      sessionStorage.removeItem(USER_KEY);
      sessionStorage.removeItem(TOKEN_KEY);
      return null;
    }
  }
}

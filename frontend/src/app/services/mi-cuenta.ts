import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Membresia } from './membresia';
import { Pago } from './pago';
import { Socio } from './socio';
import { API_URL } from './api-url';

const MI_CUENTA_URL = `${API_URL}/mi-cuenta`;

export interface EjercicioRutina {
  dia: string;
  nombre: string;
  series: number;
  repeticiones: number;
  notas: string;
}

export interface RutinaEntrenamiento {
  socioId: string;
  ejercicios: EjercicioRutina[];
  actualizadaEn: string;
}

@Injectable({ providedIn: 'root' })
export class MiCuentaService {
  private readonly http = inject(HttpClient);

  perfil(): Observable<Socio> {
    return this.http.get<Socio>(MI_CUENTA_URL);
  }

  membresias(): Observable<Membresia[]> {
    return this.http.get<Membresia[]>(`${MI_CUENTA_URL}/membresias`);
  }

  pagos(): Observable<Pago[]> {
    return this.http.get<Pago[]>(`${MI_CUENTA_URL}/pagos`);
  }

  inscribirse(planId: string): Observable<Membresia> {
    return this.http.post<Membresia>(`${MI_CUENTA_URL}/inscripciones`, { planId });
  }

  registrarPago(membresiaId: string): Observable<Pago> {
    return this.http.post<Pago>(
      `${MI_CUENTA_URL}/membresias/${membresiaId}/pago-simulado`,
      {},
    );
  }

  renovarMembresia(membresiaId: string, planId: string): Observable<Membresia> {
    return this.http.post<Membresia>(
      `${MI_CUENTA_URL}/membresias/${membresiaId}/renovar`,
      { planId },
    );
  }

  cancelarMembresia(membresiaId: string): Observable<Membresia> {
    return this.http.patch<Membresia>(
      `${MI_CUENTA_URL}/membresias/${membresiaId}/cancelar`,
      {},
    );
  }

  rutina(): Observable<RutinaEntrenamiento | null> {
    return this.http.get<RutinaEntrenamiento | null>(`${MI_CUENTA_URL}/rutina`);
  }

  guardarRutina(ejercicios: EjercicioRutina[]): Observable<RutinaEntrenamiento> {
    return this.http.put<RutinaEntrenamiento>(`${MI_CUENTA_URL}/rutina`, { ejercicios });
  }

  eliminarRutina(): Observable<void> {
    return this.http.delete<void>(`${MI_CUENTA_URL}/rutina`);
  }

  actualizarPerfil(datos: { nombre: string; apellido: string; telefono: string }): Observable<Socio> {
    return this.http.put<Socio>(MI_CUENTA_URL, datos);
  }

  cambiarPassword(passwordActual: string, passwordNueva: string): Observable<void> {
    return this.http.patch<void>(`${MI_CUENTA_URL}/password`, {
      passwordActual,
      passwordNueva,
    });
  }
}

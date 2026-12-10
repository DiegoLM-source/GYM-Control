import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api-url';

export interface Membresia {
  id?: string;

  socioId: string;
  nombreSocio: string;
  documentoSocio: string;

  planId: string;
  nombrePlan: string;
  renovacionDeMembresiaId?: string | null;

  duracionDiasContratada: number;

  fechaInicio: string | null;
  fechaVencimiento: string | null;

  precioContratado: number;

  estado: 'PENDIENTE_PAGO' | 'ACTIVA' | 'PROGRAMADA' | 'VENCIDA' | 'CANCELADA';
}

export interface CrearMembresiaRequest {
  socioId: string;
  planId: string;
}

@Injectable({
  providedIn: 'root'
})
export class MembresiaService {

  private apiUrl = `${API_URL}/membresias`;

  constructor(private http: HttpClient) {}

  obtenerMembresias(): Observable<Membresia[]> {
    return this.http.get<Membresia[]>(this.apiUrl);
  }

  obtenerMembresiasPorSocio(socioId: string): Observable<Membresia[]> {
    return this.http.get<Membresia[]>(
      `${this.apiUrl}/socio/${socioId}`
    );
  }

  obtenerMembresia(id: string): Observable<Membresia> {
    return this.http.get<Membresia>(`${this.apiUrl}/${id}`);
  }

  registrarMembresia(
    datos: CrearMembresiaRequest
  ): Observable<Membresia> {
    return this.http.post<Membresia>(this.apiUrl, datos);
  }

  cancelarMembresia(id: string): Observable<Membresia> {
    return this.http.patch<Membresia>(
      `${this.apiUrl}/${id}/cancelar`,
      {}
    );
  }
}

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api-url';

export type MetodoPago =
  | 'EFECTIVO'
  | 'TRANSFERENCIA'
  | 'TARJETA_DEBITO'
  | 'TARJETA_CREDITO'
  | 'SIMULACION';

export interface Pago {
  id?: string;
  membresiaId: string;
  socioId: string;
  nombreSocio: string;
  documentoSocio: string;
  nombrePlan: string;
  valor: number;
  metodoPago: MetodoPago;
  fechaPago: string;
  estado: string;
}

export interface CrearPagoRequest {
  membresiaId: string;
  metodoPago: MetodoPago;
}

@Injectable({
  providedIn: 'root'
})
export class PagoService {

  private apiUrl = `${API_URL}/pagos`;

  constructor(private http: HttpClient) {}

  obtenerPagos(): Observable<Pago[]> {
    return this.http.get<Pago[]>(this.apiUrl);
  }

  obtenerPagosPorSocio(socioId: string): Observable<Pago[]> {
    return this.http.get<Pago[]>(`${this.apiUrl}/socio/${socioId}`);
  }

  obtenerPago(id: string): Observable<Pago> {
    return this.http.get<Pago>(`${this.apiUrl}/${id}`);
  }

  registrarPago(datos: CrearPagoRequest): Observable<Pago> {
    return this.http.post<Pago>(this.apiUrl, datos);
  }
}
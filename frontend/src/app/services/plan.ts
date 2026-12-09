import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api-url';

export interface CambioPrecio {
  precioAnterior: number;
  precioNuevo: number;
  fechaCambio: string;
}

export interface Plan {
  id?: string;
  nombre: string;
  duracionDias: number;
  precio: number;
  activo: boolean;
  historialPrecios?: CambioPrecio[];
}

@Injectable({
  providedIn: 'root'
})
export class PlanService {

  private http = inject(HttpClient);

  private apiUrl = `${API_URL}/planes`;

  obtenerPlanes(): Observable<Plan[]> {
    return this.http.get<Plan[]>(this.apiUrl);
  }

  obtenerPlanesActivos(): Observable<Plan[]> {
    return this.http.get<Plan[]>(`${this.apiUrl}/activos`);
  }

  obtenerPlan(id: string): Observable<Plan> {
    return this.http.get<Plan>(`${this.apiUrl}/${id}`);
  }

  registrarPlan(plan: Plan): Observable<Plan> {
    return this.http.post<Plan>(this.apiUrl, plan);
  }

  actualizarPlan(id: string, plan: Plan): Observable<Plan> {
    return this.http.put<Plan>(`${this.apiUrl}/${id}`, plan);
  }

  cambiarEstado(id: string, activo: boolean): Observable<Plan> {
    return this.http.patch<Plan>(
      `${this.apiUrl}/${id}/estado?activo=${activo}`,
      {}
    );
  }
}
import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';

import { PlanService, Plan } from '../../services/plan';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-planes',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatIconModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule
  ],
  templateUrl: './planes.html',
  styleUrl: './planes.scss'
})
export class PlanesComponent implements OnInit {

  private planService = inject(PlanService);
  private cdr = inject(ChangeDetectorRef);
  private auth = inject(AuthService);

  get esAdministrador(): boolean {
    return this.auth.currentUser()?.rol === 'ADMINISTRADOR';
  }

  planes: Plan[] = [];

  cargando = false;
  error = false;

  mostrarFormulario = false;
  mostrarHistorial = false;

  editando = false;
  planSeleccionado: Plan | null = null;

  formulario: Plan = this.nuevoFormulario();

  ngOnInit(): void {
    this.cargarPlanes();
  }

  nuevoFormulario(): Plan {
    return {
      nombre: '',
      duracionDias: 30,
      precio: 0,
      activo: true,
      historialPrecios: []
    };
  }

  cargarPlanes(): void {
    this.cargando = true;
    this.error = false;

    this.planService.obtenerPlanes().subscribe({
      next: (datos) => {
        this.planes = datos;
        this.cargando = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Error al cargar planes:', err);
        this.error = true;
        this.cargando = false;
        this.cdr.markForCheck();
      }
    });
  }

  abrirFormulario(): void {
    this.editando = false;
    this.formulario = this.nuevoFormulario();
    this.mostrarFormulario = true;
  }

  editarPlan(plan: Plan): void {
    this.editando = true;
    this.formulario = { ...plan };
    this.planSeleccionado = plan;
    this.mostrarFormulario = true;
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.planSeleccionado = null;
  }

  guardarPlan(): void {
    if (
      !this.formulario.nombre.trim() ||
      this.formulario.duracionDias <= 0 ||
      this.formulario.precio <= 0
    ) {
      alert('Completa todos los campos correctamente.');
      return;
    }

    const operacion = this.editando && this.formulario.id
      ? this.planService.actualizarPlan(this.formulario.id, this.formulario)
      : this.planService.registrarPlan(this.formulario);

    operacion.subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarPlanes();
      },
      error: (err) => {
        console.error('Error al guardar plan:', err);
        alert(err.error?.message || 'No fue posible guardar el plan.');
      }
    });
  }

  cambiarEstado(plan: Plan): void {
    if (!plan.id) return;

    const nuevoEstado = !plan.activo;

    this.planService.cambiarEstado(plan.id, nuevoEstado).subscribe({
      next: () => this.cargarPlanes(),
      error: (err) => {
        console.error('Error al cambiar estado:', err);
        alert('No fue posible cambiar el estado del plan.');
      }
    });
  }

  verHistorial(plan: Plan): void {
    this.planSeleccionado = plan;
    this.mostrarHistorial = true;
  }

  cerrarHistorial(): void {
    this.mostrarHistorial = false;
    this.planSeleccionado = null;
  }

  formatearPrecio(precio: number): string {
    return precio.toLocaleString('es-CO', {
      style: 'currency',
      currency: 'COP',
      maximumFractionDigits: 0
    });
  }
  
  get planesActivos(): number {
    return this.planes.filter(plan => plan.activo).length;
  }

  get planesInactivos(): number {
    return this.planes.filter(plan => !plan.activo).length;
  }
}

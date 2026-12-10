import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  Membresia,
  MembresiaService
} from '../../services/membresia';

import { Socio, SocioService } from '../../services/socio';
import { Plan, PlanService } from '../../services/plan';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-membresias',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './membresias.html',
  styleUrl: './membresias.scss'
})
export class MembresiasComponent implements OnInit {

  membresias: Membresia[] = [];
  private auth = inject(AuthService);
  socios: Socio[] = [];
  planes: Plan[] = [];

  cargando = false;
  guardando = false;

  modalAbierto = false;

  busqueda = '';
  filtroEstado = 'TODOS';

  socioSeleccionado = '';
  planSeleccionado = '';

  mensajeError = '';
  mensajeExito = '';

  constructor(
    private membresiaService: MembresiaService,
    private socioService: SocioService,
    private planService: PlanService,
    private cdr: ChangeDetectorRef
  ) {}

  get esAdministrador(): boolean {
    return this.auth.currentUser()?.rol === 'ADMINISTRADOR';
  }

  ngOnInit(): void {
    this.cargarDatos();
  }

  cargarDatos(): void {
    this.cargando = true;

    this.membresiaService.obtenerMembresias().subscribe({
      next: (datos) => {
        this.membresias = datos ?? [];
        this.cargando = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Error al cargar membresías:', error);
        this.mensajeError = 'No fue posible cargar las membresías.';
        this.cargando = false;
        this.cdr.markForCheck();
      }
    });

    this.socioService.obtenerSocios().subscribe({
      next: (datos) => {
        this.socios = datos ?? [];
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Error al cargar socios:', error);
      }
    });

    this.planService.obtenerPlanesActivos().subscribe({
      next: (datos) => {
        this.planes = datos ?? [];
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Error al cargar planes:', error);
      }
    });
  }

  get membresiasFiltradas(): Membresia[] {
    const texto = this.busqueda.trim().toLowerCase();

    return this.membresias.filter((membresia) => {
      const coincideBusqueda =
        !texto ||
        membresia.nombreSocio.toLowerCase().includes(texto) ||
        membresia.documentoSocio.toLowerCase().includes(texto) ||
        membresia.nombrePlan.toLowerCase().includes(texto);

      const coincideEstado =
        this.filtroEstado === 'TODOS' ||
        membresia.estado === this.filtroEstado;

      return coincideBusqueda && coincideEstado;
    });
  }

  get totalMembresias(): number {
    return this.membresias.length;
  }

  get membresiasActivas(): number {
    return this.membresias.filter(m => m.estado === 'ACTIVA').length;
  }

  get membresiasVencidas(): number {
    return this.membresias.filter(m => m.estado === 'VENCIDA').length;
  }

  get membresiasCanceladas(): number {
    return this.membresias.filter(m => m.estado === 'CANCELADA').length;
  }

  get membresiasPendientesPago(): number {
    return this.membresias.filter(m => m.estado === 'PENDIENTE_PAGO').length;
  }

  get membresiasProgramadas(): number {
    return this.membresias.filter(m => m.estado === 'PROGRAMADA').length;
  }

  get sociosActivos(): Socio[] {
    return this.socios.filter(
      socio => socio.estado === 'ACTIVO'
    );
  }

  abrirFormulario(): void {
    this.socioSeleccionado = '';
    this.planSeleccionado = '';
    this.mensajeError = '';
    this.mensajeExito = '';
    this.modalAbierto = true;
  }

  cerrarFormulario(): void {
    if (this.guardando) {
      return;
    }

    this.modalAbierto = false;
    this.mensajeError = '';
  }

  guardarMembresia(): void {
    this.mensajeError = '';
    this.mensajeExito = '';

    if (!this.socioSeleccionado || !this.planSeleccionado) {
      this.mensajeError = 'Selecciona un socio y un plan.';
      return;
    }

    this.guardando = true;

    this.membresiaService.registrarMembresia({
      socioId: this.socioSeleccionado,
      planId: this.planSeleccionado
    }).subscribe({
      next: () => {
        this.guardando = false;
        this.modalAbierto = false;
        this.mensajeExito = 'Membresía registrada correctamente.';

        this.cargarDatos();
        this.cdr.markForCheck();
      },
      error: (error) => {
        this.guardando = false;

        if (error.status === 409) {
          this.mensajeError =
            'Este socio ya tiene una membresía activa.';
        } else if (error.status === 400) {
          this.mensajeError =
            error.error?.message || 'No se pudo registrar la membresía.';
        } else if (error.status === 404) {
          this.mensajeError =
            'El socio o el plan seleccionado ya no existe.';
        } else {
          this.mensajeError =
            'Ocurrió un error al registrar la membresía.';
        }

        this.cdr.markForCheck();
      }
    });
  }

  cancelarMembresia(membresia: Membresia): void {
    if (!['ACTIVA', 'PENDIENTE_PAGO', 'PROGRAMADA'].includes(membresia.estado) || !membresia.id) {
      return;
    }

    const confirmar = window.confirm(
      `¿Estás seguro de cancelar la membresía de ${membresia.nombreSocio}?`
    );

    if (!confirmar) {
      return;
    }

    this.membresiaService.cancelarMembresia(membresia.id).subscribe({
      next: () => {
        this.mensajeExito = 'Membresía cancelada correctamente.';
        this.mensajeError = '';
        this.cargarDatos();
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Error al cancelar membresía:', error);

        this.mensajeError =
          error.error?.detail || error.error?.message || 'No fue posible cancelar la membresía.';

        this.cdr.markForCheck();
      }
    });
  }

  formatearPrecio(precio: number): string {
    return new Intl.NumberFormat('es-CO', {
      style: 'currency',
      currency: 'COP',
      maximumFractionDigits: 0
    }).format(precio);
  }

  formatearFecha(fecha: string | null): string {
    if (!fecha) {
      return 'Pendiente de pago';
    }

    const partes = fecha.split('-');

    if (partes.length !== 3) {
      return fecha;
    }

    return `${partes[2]}/${partes[1]}/${partes[0]}`;
  }

  obtenerClaseEstado(estado: string): string {
    switch (estado) {
      case 'ACTIVA':
        return 'estado-activa';
      case 'PROGRAMADA':
        return 'estado-programada';
      case 'VENCIDA':
        return 'estado-vencida';
      case 'CANCELADA':
        return 'estado-cancelada';
      case 'PENDIENTE_PAGO':
        return 'estado-pendiente';
      default:
        return '';
    }
  }
}

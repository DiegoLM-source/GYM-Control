import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, of, timeout } from 'rxjs';
import { Membresia } from '../../services/membresia';
import { MiCuentaService } from '../../services/mi-cuenta';
import { Pago } from '../../services/pago';
import { Plan, PlanService } from '../../services/plan';
import { Socio } from '../../services/socio';

@Component({
  selector: 'app-mi-cuenta',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './mi-cuenta.html',
  styleUrl: './mi-cuenta.scss',
})
export class MiCuentaComponent implements OnInit {
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly cuentaService = inject(MiCuentaService);
  private readonly planService = inject(PlanService);

  perfil: Socio | null = null;
  membresias: Membresia[] = [];
  pagos: Pago[] = [];
  planes: Plan[] = [];
  cargando = false;
  error = '';
  mensaje = '';
  planEnProceso = '';
  membresiaEnProceso = '';
  modalPerfil = false;
  modalPassword = false;
  formularioPerfil = { nombre: '', apellido: '', telefono: '' };
  formularioPassword = { actual: '', nueva: '', confirmar: '' };

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.error = '';
    setTimeout(() => {
      if (this.cargando) {
        this.error = 'No fue posible cargar tu cuenta. Inténtalo de nuevo.';
        this.cargando = false;
        this.changeDetector.markForCheck();
      }
    }, 12000);
    let pendientes = 4;
    const finalizar = () => {
      pendientes -= 1;
      if (pendientes === 0) {
        this.cargando = false;
      }
      this.changeDetector.markForCheck();
    };
    this.cuentaService.perfil().pipe(
      timeout(10000),
      catchError(() => of(null)),
      finalize(finalizar),
    ).subscribe((perfil) => {
      if (perfil) {
        this.perfil = perfil;
      } else {
        this.error = 'No fue posible cargar algunos datos de tu cuenta.';
      }
    });

    this.cuentaService.membresias().pipe(
      timeout(10000),
      catchError(() => of(null)),
      finalize(finalizar),
    ).subscribe((membresias) => {
      if (membresias) {
        this.membresias = membresias;
      } else {
        this.error = 'No fue posible cargar algunos datos de tu cuenta.';
      }
    });

    this.cuentaService.pagos().pipe(
      timeout(10000),
      catchError(() => of(null)),
      finalize(finalizar),
    ).subscribe((pagos) => {
      if (pagos) {
        this.pagos = pagos;
      } else {
        this.error = 'No fue posible cargar algunos datos de tu cuenta.';
      }
    });

    this.planService.obtenerPlanesActivos().pipe(
      timeout(10000),
      catchError(() => of(null)),
      finalize(finalizar),
    ).subscribe((planes) => {
      if (planes) {
        this.planes = planes;
      } else {
        this.error = 'No fue posible cargar algunos datos de tu cuenta.';
      }
    });
  }

  abrirPerfil(): void {
    if (!this.perfil) return;
    this.formularioPerfil = {
      nombre: this.perfil.nombre,
      apellido: this.perfil.apellido,
      telefono: this.perfil.telefono ?? '',
    };
    this.error = '';
    this.modalPerfil = true;
  }

  guardarPerfil(): void {
    this.error = '';
    this.cuentaService.actualizarPerfil(this.formularioPerfil).subscribe({
      next: (perfil) => {
        this.perfil = perfil;
        this.modalPerfil = false;
        this.mensaje = 'Tus datos fueron actualizados.';
        this.changeDetector.markForCheck();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail || error.error?.message || 'No fue posible actualizar tus datos.';
        this.changeDetector.markForCheck();
      },
    });
  }

  abrirPassword(): void {
    this.formularioPassword = { actual: '', nueva: '', confirmar: '' };
    this.error = '';
    this.modalPassword = true;
  }

  cambiarPassword(): void {
    if (this.formularioPassword.nueva !== this.formularioPassword.confirmar) {
      this.error = 'La nueva contraseña y la confirmación no coinciden.';
      return;
    }
    this.error = '';
    this.cuentaService.cambiarPassword(
      this.formularioPassword.actual,
      this.formularioPassword.nueva,
    ).subscribe({
      next: () => {
        this.modalPassword = false;
        this.mensaje = 'Contraseña cambiada correctamente.';
        this.changeDetector.markForCheck();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail || error.error?.message || 'No fue posible cambiar la contraseña.';
        this.changeDetector.markForCheck();
      },
    });
  }

  get membresiaActiva(): boolean {
    return this.membresias.some((item) => item.estado === 'ACTIVA');
  }

  get pagoPendiente(): Membresia | undefined {
    return this.membresias.find((item) => item.estado === 'PENDIENTE_PAGO');
  }

  contratar(plan: Plan): void {
    if (this.planEnProceso || this.membresiaActiva || this.pagoPendiente) return;
    this.planEnProceso = plan.id ?? '';
    this.error = '';
    this.mensaje = '';
    this.cuentaService.inscribirse(plan.id ?? '').subscribe({
      next: () => {
        this.mensaje = 'Plan reservado. Completa la simulación para activar tu membresía.';
        this.planEnProceso = '';
        this.changeDetector.markForCheck();
        this.cargar();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No fue posible iniciar la inscripción.';
        this.planEnProceso = '';
        this.changeDetector.markForCheck();
      },
    });
  }

  simularPago(membresia: Membresia): void {
    if (!membresia.id || this.membresiaEnProceso) return;
    this.membresiaEnProceso = membresia.id;
    this.error = '';
    this.mensaje = '';
    this.cuentaService.pagarSimulado(membresia.id).subscribe({
      next: () => {
        this.mensaje = 'Pago simulado aprobado. Tu membresía está activa.';
        this.membresiaEnProceso = '';
        this.changeDetector.markForCheck();
        this.cargar();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No fue posible completar el pago simulado.';
        this.membresiaEnProceso = '';
        this.changeDetector.markForCheck();
      },
    });
  }

  formatoPrecio(precio: number): string {
    return new Intl.NumberFormat('es-CO', {
      style: 'currency',
      currency: 'COP',
      maximumFractionDigits: 0,
    }).format(precio || 0);
  }

  formatoFecha(fecha: string | null): string {
    return fecha
      ? new Date(`${fecha}T00:00:00`).toLocaleDateString('es-CO')
      : 'Pendiente de activación';
  }

  formatoFechaHora(fecha: string): string {
    return new Date(fecha).toLocaleString('es-CO', {
      dateStyle: 'medium',
      timeStyle: 'short',
    });
  }
}

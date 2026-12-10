import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, finalize, of, timeout } from 'rxjs';
import { Membresia } from '../../services/membresia';
import { EjercicioRutina, MiCuentaService, RutinaEntrenamiento } from '../../services/mi-cuenta';
import { Pago } from '../../services/pago';
import { Plan, PlanService } from '../../services/plan';
import { Socio } from '../../services/socio';

type SeccionCuenta = 'resumen' | 'pagos' | 'rutina' | 'ajustes';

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
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  perfil: Socio | null = null;
  membresias: Membresia[] = [];
  pagos: Pago[] = [];
  planes: Plan[] = [];
  rutina: RutinaEntrenamiento | null = null;
  ejerciciosRutina: EjercicioRutina[] = [this.nuevoEjercicio()];
  seccion: SeccionCuenta = 'resumen';
  cargando = false;
  error = '';
  mensaje = '';
  planEnProceso = '';
  membresiaEnProceso = '';
  renovacionEnProceso = '';
  cancelacionEnProceso = '';
  rutinaEnProceso = false;
  membresiaParaRenovar: Membresia | null = null;
  planRenovacionId = '';
  modalRenovacion = false;
  modalPerfil = false;
  modalPassword = false;
  formularioPerfil = { nombre: '', apellido: '', telefono: '' };
  formularioPassword = { actual: '', nueva: '', confirmar: '' };

  ngOnInit(): void {
    this.route.queryParamMap.subscribe((params) => {
      const section = params.get('section');
      if (section === 'pagos' || section === 'rutina' || section === 'ajustes') {
        this.seccion = section;
      } else {
        this.seccion = 'resumen';
      }
      this.changeDetector.markForCheck();
    });
    this.cargar();
  }

  seleccionarSeccion(seccion: SeccionCuenta): void {
    this.seccion = seccion;
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { section: seccion === 'resumen' ? null : seccion },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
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
    let pendientes = 5;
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

    this.cuentaService.rutina().pipe(
      timeout(10000),
      catchError(() => {
        this.error = 'No fue posible cargar tu rutina de entrenamiento.';
        return of(null);
      }),
      finalize(finalizar),
    ).subscribe((rutina) => {
      this.rutina = rutina;
      this.ejerciciosRutina = rutina?.ejercicios.map((ejercicio) => ({ ...ejercicio }))
        ?? [this.nuevoEjercicio()];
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
    return this.membresias.some((item) =>
      item.estado === 'ACTIVA' || item.estado === 'PROGRAMADA');
  }

  get pagoPendiente(): Membresia | undefined {
    return this.membresias.find((item) => item.estado === 'PENDIENTE_PAGO');
  }

  get avisos(): Array<{ tipo: 'warning' | 'info'; texto: string }> {
    const resultado: Array<{ tipo: 'warning' | 'info'; texto: string }> = [];
    for (const membresia of this.membresias) {
      if (membresia.estado === 'PENDIENTE_PAGO') {
        resultado.push({
          tipo: 'warning',
          texto: `Tienes un pago pendiente para ${membresia.nombrePlan}. Completa la simulación para activar o renovar.`,
        });
      } else if (membresia.estado === 'PROGRAMADA' && membresia.fechaInicio) {
        resultado.push({
          tipo: 'info',
          texto: `Tu renovación de ${membresia.nombrePlan} comenzará el ${this.formatoFecha(membresia.fechaInicio)}.`,
        });
      } else if (membresia.estado === 'ACTIVA' && membresia.fechaVencimiento) {
        const dias = this.diasHasta(membresia.fechaVencimiento);
        if (dias < 0) {
          resultado.push({
            tipo: 'warning',
            texto: `Tu membresía ${membresia.nombrePlan} está vencida. Puedes renovarla con un pago simulado.`,
          });
        } else if (dias <= 7) {
          resultado.push({
            tipo: 'warning',
            texto: dias === 0
              ? `Tu membresía ${membresia.nombrePlan} vence hoy. Puedes renovarla manualmente.`
              : `Tu membresía ${membresia.nombrePlan} vence en ${dias} ${dias === 1 ? 'día' : 'días'}. Puedes renovarla manualmente.`,
          });
        }
      } else if (membresia.estado === 'VENCIDA') {
        resultado.push({
          tipo: 'warning',
          texto: `Tu membresía ${membresia.nombrePlan} venció. Puedes renovarla con un pago simulado.`,
        });
      }
    }
    return resultado;
  }

  puedeRenovar(membresia: Membresia): boolean {
    const estadoRenovable = ['ACTIVA', 'VENCIDA', 'CANCELADA'].includes(membresia.estado);
    const existePendiente = this.membresias.some((item) => item.estado === 'PENDIENTE_PAGO');
    const existeProgramada = this.membresias.some((item) => item.estado === 'PROGRAMADA');
    return estadoRenovable && !existePendiente && !existeProgramada;
  }

  puedeCancelar(membresia: Membresia): boolean {
    if (!['ACTIVA', 'PENDIENTE_PAGO', 'PROGRAMADA'].includes(membresia.estado)) return false;
    if (membresia.estado !== 'ACTIVA') return true;
    return !this.membresias.some((item) =>
      item.renovacionDeMembresiaId === membresia.id
      && ['PENDIENTE_PAGO', 'PROGRAMADA'].includes(item.estado));
  }

  tieneRenovacionVigente(membresia: Membresia): boolean {
    return this.membresias.some((item) =>
      item.renovacionDeMembresiaId === membresia.id
      && ['PENDIENTE_PAGO', 'PROGRAMADA'].includes(item.estado));
  }

  abrirRenovacion(membresia: Membresia): void {
    if (!membresia.id || !this.puedeRenovar(membresia)) return;
    this.membresiaParaRenovar = membresia;
    this.planRenovacionId = membresia.planId;
    this.error = '';
    this.modalRenovacion = true;
  }

  renovarMembresia(): void {
    const membresia = this.membresiaParaRenovar;
    if (!membresia?.id || !this.planRenovacionId || this.renovacionEnProceso) return;
    this.renovacionEnProceso = membresia.id;
    this.error = '';
    this.cuentaService.renovarMembresia(membresia.id, this.planRenovacionId).subscribe({
      next: () => {
        this.modalRenovacion = false;
        this.mensaje = 'Renovación reservada. Completa el pago simulado para confirmar.';
        this.renovacionEnProceso = '';
        this.changeDetector.markForCheck();
        this.cargar();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No fue posible iniciar la renovación.';
        this.renovacionEnProceso = '';
        this.changeDetector.markForCheck();
      },
    });
  }

  cancelarMembresia(membresia: Membresia): void {
    if (!membresia.id || !this.puedeCancelar(membresia) || this.cancelacionEnProceso) return;
    if (typeof window !== 'undefined'
      && !window.confirm('La membresía se cancelará inmediatamente. Un pago simulado permanecerá en el historial; no se realizó ningún cobro ni hay reembolso. ¿Deseas continuar?')) {
      return;
    }
    this.cancelacionEnProceso = membresia.id;
    this.error = '';
    this.cuentaService.cancelarMembresia(membresia.id).subscribe({
      next: () => {
        this.mensaje = 'La membresía fue cancelada inmediatamente.';
        this.cancelacionEnProceso = '';
        this.changeDetector.markForCheck();
        this.cargar();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No fue posible cancelar la membresía.';
        this.cancelacionEnProceso = '';
        this.changeDetector.markForCheck();
      },
    });
  }

  agregarEjercicio(): void {
    if (this.ejerciciosRutina.length < 50) {
      this.ejerciciosRutina = [...this.ejerciciosRutina, this.nuevoEjercicio()];
    }
  }

  quitarEjercicio(indice: number): void {
    this.ejerciciosRutina = this.ejerciciosRutina.filter((_, index) => index !== indice);
  }

  guardarRutina(): void {
    if (this.ejerciciosRutina.length === 0 || this.rutinaEnProceso) return;
    this.rutinaEnProceso = true;
    this.error = '';
    this.cuentaService.guardarRutina(this.ejerciciosRutina).subscribe({
      next: (rutina) => {
        this.rutina = rutina;
        this.ejerciciosRutina = rutina.ejercicios.map((ejercicio) => ({ ...ejercicio }));
        this.mensaje = 'Tu rutina de entrenamiento fue guardada.';
        this.rutinaEnProceso = false;
        this.changeDetector.markForCheck();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No fue posible guardar tu rutina.';
        this.rutinaEnProceso = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  eliminarRutina(): void {
    if (!this.rutina || this.rutinaEnProceso) return;
    if (typeof window !== 'undefined'
      && !window.confirm('¿Deseas eliminar tu rutina guardada?')) {
      return;
    }
    this.rutinaEnProceso = true;
    this.error = '';
    this.cuentaService.eliminarRutina().subscribe({
      next: () => {
        this.rutina = null;
        this.ejerciciosRutina = [this.nuevoEjercicio()];
        this.mensaje = 'Tu rutina fue eliminada.';
        this.rutinaEnProceso = false;
        this.changeDetector.markForCheck();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No fue posible eliminar tu rutina.';
        this.rutinaEnProceso = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  verComprobante(pago: Pago): void {
    if (typeof window === 'undefined') return;
    const ventana = window.open('', '_blank', 'width=800,height=700');
    if (!ventana) {
      this.error = 'Permite las ventanas emergentes para imprimir el comprobante.';
      return;
    }
    const contenido = (valor: string | number | undefined): string => this.escaparHtml(String(valor ?? '—'));
    ventana.document.write(`<!doctype html>
      <html lang="es"><head><meta charset="utf-8"><title>Comprobante ${contenido(pago.id)}</title>
      <style>
        body{font:16px Arial,sans-serif;color:#172033;max-width:680px;margin:48px auto;padding:24px}
        header{border-bottom:2px solid #3568e8;padding-bottom:16px;margin-bottom:24px}
        h1{font-size:24px;margin:0 0 8px}p{color:#56637a}
        dl{display:grid;grid-template-columns:1fr 2fr;gap:12px}
        dt{font-weight:bold}dd{margin:0;word-break:break-word}
        .simulation{margin-top:24px;padding:14px;background:#fff7e2;border-radius:8px}
        @media print{body{margin:0 auto}}
      </style></head><body>
      <header><h1>GYM CONTROL</h1><p>Comprobante informativo · Pago simulado</p></header>
      <dl>
        <dt>Referencia</dt><dd>${contenido(pago.id)}</dd>
        <dt>Socio</dt><dd>${contenido(this.perfil?.nombre)} ${contenido(this.perfil?.apellido)}</dd>
        <dt>Documento</dt><dd>${contenido(this.perfil?.documento)}</dd>
        <dt>Plan</dt><dd>${contenido(pago.nombrePlan)}</dd>
        <dt>Valor simulado</dt><dd>${contenido(this.formatoPrecio(pago.valor))}</dd>
        <dt>Fecha</dt><dd>${contenido(this.formatoFechaHora(pago.fechaPago))}</dd>
        <dt>Método</dt><dd>${contenido(pago.metodoPago)}</dd>
        <dt>Estado</dt><dd>${contenido(pago.estado)}</dd>
      </dl>
      <p class="simulation">Este comprobante corresponde a una transacción ficticia. No se realizó ningún cobro ni debe usarse como comprobante fiscal.</p>
      <script>window.onload=()=>window.print();</script></body></html>`);
    ventana.document.close();
    ventana.focus();
  }

  formatoEstado(estado: string): string {
    switch (estado) {
      case 'PENDIENTE_PAGO': return 'PENDIENTE DE PAGO';
      case 'PROGRAMADA': return 'PROGRAMADA';
      default: return estado;
    }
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

  private nuevoEjercicio(): EjercicioRutina {
    return { dia: 'Lunes', nombre: '', series: 3, repeticiones: 10, notas: '' };
  }

  private diasHasta(fecha: string): number {
    const [year, month, day] = fecha.split('-').map(Number);
    const vencimiento = Date.UTC(year, month - 1, day);
    const hoy = new Date();
    const inicioHoy = Date.UTC(hoy.getFullYear(), hoy.getMonth(), hoy.getDate());
    return Math.round((vencimiento - inicioHoy) / 86_400_000);
  }

  private escaparHtml(valor: string): string {
    const entidades: Record<string, string> = {
      '&': '&amp;',
      '<': '&lt;',
      '>': '&gt;',
      '"': '&quot;',
      "'": '&#39;',
    };
    return valor.replace(/[&<>"']/g, (caracter) => entidades[caracter] ?? caracter);
  }
}

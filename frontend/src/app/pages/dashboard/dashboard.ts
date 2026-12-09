import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { forkJoin, of } from 'rxjs';
import { AsistenciaService } from '../../services/asistencia';
import { AuthService } from '../../services/auth';
import { MembresiaService } from '../../services/membresia';
import { PagoService } from '../../services/pago';
import { SocioService } from '../../services/socio';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatIconModule
  ],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class DashboardComponent implements OnInit {

  private socioService = inject(SocioService);
  private membresiaService = inject(MembresiaService);
  private asistenciaService = inject(AsistenciaService);
  private pagoService = inject(PagoService);
  private auth = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  hoy = new Date();

  totalSocios = 0;
  sociosActivos = 0;
  sociosInactivos = 0;
  porcentajeActivos = 0;
  membresiasActivas = 0;
  membresiasPendientes = 0;
  membresiasVencidas = 0;
  asistenciasHoy = 0;
  totalRecaudado = 0;
  membresiasPorVencer = 0;

  cargando = true;
  error = '';

  ngOnInit(): void {
    this.cargarDatos();
  }

  get esAdministrador(): boolean {
    return this.auth.currentUser()?.rol === 'ADMINISTRADOR';
  }

  cargarDatos(): void {
    this.cargando = true;
    this.error = '';

    const hoy = this.formatoFechaApi(this.hoy);
    forkJoin({
      socios: this.socioService.obtenerSocios(),
      membresias: this.membresiaService.obtenerMembresias(),
      asistencias: this.asistenciaService.listar(hoy),
      pagos: this.esAdministrador ? this.pagoService.obtenerPagos() : of([]),
    }).subscribe({
      next: ({ socios, membresias, asistencias, pagos }) => {
        this.totalSocios = socios.length;
        this.sociosActivos = socios.filter(
          socio => socio.estado?.trim().toUpperCase() === 'ACTIVO'
        ).length;
        this.sociosInactivos = this.totalSocios - this.sociosActivos;
        this.porcentajeActivos = this.totalSocios > 0
          ? Math.round((this.sociosActivos / this.totalSocios) * 100)
          : 0;
        this.membresiasActivas = membresias.filter(item => item.estado === 'ACTIVA').length;
        this.membresiasPendientes = membresias.filter(item => item.estado === 'PENDIENTE_PAGO').length;
        this.membresiasVencidas = membresias.filter(item => item.estado === 'VENCIDA').length;
        const limite = new Date();
        limite.setDate(limite.getDate() + 7);
        this.membresiasPorVencer = membresias.filter((item) => {
          if (item.estado !== 'ACTIVA' || !item.fechaVencimiento) return false;
          const vencimiento = new Date(`${item.fechaVencimiento}T23:59:59`);
          return vencimiento >= this.hoy && vencimiento <= limite;
        }).length;
        this.asistenciasHoy = asistencias.length;
        this.totalRecaudado = pagos.reduce(
          (total, pago) => total + Number(pago.valor || 0),
          0
        );
        this.cargando = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Error al cargar el resumen del Dashboard:', error);
        this.error = 'No fue posible conectar con el servidor.';
        this.cargando = false;
        this.cdr.markForCheck();
      }
    });
  }

  formatoMoneda(valor: number): string {
    return new Intl.NumberFormat('es-CO', {
      style: 'currency',
      currency: 'COP',
      maximumFractionDigits: 0,
    }).format(valor || 0);
  }

  private formatoFechaApi(fecha: Date): string {
    const año = fecha.getFullYear();
    const mes = String(fecha.getMonth() + 1).padStart(2, '0');
    const día = String(fecha.getDate()).padStart(2, '0');
    return `${año}-${mes}-${día}`;
  }
}


import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  PagoService,
  Pago,
  MetodoPago
} from '../../services/pago';

import { MembresiaService, Membresia } from '../../services/membresia';

@Component({
  selector: 'app-pagos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './pagos.html',
  styleUrl: './pagos.scss'
})
export class PagosComponent implements OnInit {

  pagos: Pago[] = [];
  membresias: Membresia[] = [];

  busqueda = '';
  filtroMetodo = '';

  mostrarModal = false;
  cargando = false;
  guardando = false;

  membresiaSeleccionada = '';
  metodoPago: MetodoPago = 'EFECTIVO';

  mensaje = '';
  error = '';

  constructor(
    private pagoService: PagoService,
    private membresiaService: MembresiaService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.cargarDatos();
  }

  cargarDatos(): void {
    this.cargando = true;

    this.pagoService.obtenerPagos().subscribe({
      next: (data) => {
        this.pagos = data || [];

        this.membresiaService.obtenerMembresias().subscribe({
          next: (membresias) => {
            this.membresias = membresias || [];
            this.cargando = false;
            this.cdr.markForCheck();
          },
          error: () => {
            this.error = 'No fue posible cargar las membresías.';
            this.cargando = false;
            this.cdr.markForCheck();
          }
        });
      },
      error: () => {
        this.error = 'No fue posible cargar los pagos.';
        this.cargando = false;
        this.cdr.markForCheck();
      }
    });
  }

  get pagosFiltrados(): Pago[] {
    const texto = this.busqueda.toLowerCase().trim();

    return this.pagos.filter(pago => {
      const coincideBusqueda =
        pago.nombreSocio?.toLowerCase().includes(texto) ||
        pago.documentoSocio?.toLowerCase().includes(texto) ||
        pago.nombrePlan?.toLowerCase().includes(texto);

      const coincideMetodo =
        !this.filtroMetodo ||
        pago.metodoPago === this.filtroMetodo;

      return coincideBusqueda && coincideMetodo;
    });
  }

  get membresiasDisponibles(): Membresia[] {
    const membresiasPagadas = new Set(
      this.pagos.map(pago => pago.membresiaId)
    );

    return this.membresias.filter(membresia =>
      membresia.estado === 'PENDIENTE_PAGO' &&
      !membresiasPagadas.has(membresia.id || '')
    );
  }

  get totalRecaudado(): number {
    return this.pagos.reduce(
      (total, pago) => total + Number(pago.valor || 0),
      0
    );
  }

  get totalPagos(): number {
    return this.pagos.length;
  }

  abrirModal(): void {
    this.mensaje = '';
    this.error = '';
    this.membresiaSeleccionada = '';
    this.metodoPago = 'EFECTIVO';
    this.mostrarModal = true;
  }

  cerrarModal(): void {
    if (this.guardando) {
      return;
    }

    this.mostrarModal = false;
  }

  get membresiaActual(): Membresia | undefined {
    return this.membresiasDisponibles.find(
      membresia => membresia.id === this.membresiaSeleccionada
    );
  }

  registrarPago(): void {

    if (!this.membresiaSeleccionada) {
      this.error = 'Debes seleccionar una membresía.';
      return;
    }

    if (this.guardando) {
      return;
    }

    this.guardando = true;
    this.error = '';

    this.pagoService.registrarPago({
      membresiaId: this.membresiaSeleccionada,
      metodoPago: this.metodoPago
    }).subscribe({
      next: () => {
        this.guardando = false;
        this.mostrarModal = false;
        this.mensaje = 'Pago registrado correctamente.';

        this.cargarDatos();
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.guardando = false;

        this.error =
          err.error?.detail ||
          err.error?.message ||
          err.error?.error ||
          'No fue posible registrar el pago.';

        this.cdr.markForCheck();
      }
    });
  }

  nombreMetodo(metodo: string): string {
    const nombres: Record<string, string> = {
      EFECTIVO: 'Efectivo',
      TRANSFERENCIA: 'Transferencia bancaria',
      TARJETA_DEBITO: 'Tarjeta débito',
      TARJETA_CREDITO: 'Tarjeta crédito',
      SIMULACION: 'Simulación académica'
    };

    return nombres[metodo] || metodo;
  }

  formatoMoneda(valor: number): string {
    return new Intl.NumberFormat('es-CO', {
      style: 'currency',
      currency: 'COP',
      maximumFractionDigits: 0
    }).format(valor || 0);
  }

  formatoFecha(fecha: string): string {
    if (!fecha) return '';

    return new Date(fecha).toLocaleString('es-CO', {
      dateStyle: 'medium',
      timeStyle: 'short'
    });
  }

  limpiarFiltros(): void {
    this.busqueda = '';
    this.filtroMetodo = '';
  }

  exportarCsv(): void {
    const filas = [
      ['Socio', 'Documento', 'Plan', 'Valor', 'Metodo', 'Fecha', 'Estado'],
      ...this.pagosFiltrados.map((pago) => [
        pago.nombreSocio,
        pago.documentoSocio,
        pago.nombrePlan,
        String(pago.valor),
        this.nombreMetodo(pago.metodoPago),
        this.formatoFecha(pago.fechaPago),
        pago.estado,
      ]),
    ];
    const contenido = filas
      .map((fila) => fila.map((valor) => `"${String(valor).replaceAll('"', '""')}"`).join(','))
      .join('\n');
    const blob = new Blob(['\ufeff' + contenido], { type: 'text/csv;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const enlace = document.createElement('a');
    enlace.href = url;
    enlace.download = `pagos-${new Date().toISOString().slice(0, 10)}.csv`;
    enlace.click();
    URL.revokeObjectURL(url);
  }
}
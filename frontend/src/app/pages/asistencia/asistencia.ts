import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { Asistencia, AsistenciaService } from '../../services/asistencia';
import { MembresiaService } from '../../services/membresia';
import { Socio, SocioService } from '../../services/socio';

@Component({ selector: 'app-asistencia', standalone: true, imports: [CommonModule, FormsModule], templateUrl: './asistencia.html', styleUrl: './asistencia.scss' })
export class AsistenciaComponent implements OnInit {
  private asistenciaService = inject(AsistenciaService);
  private socioService = inject(SocioService);
  private membresiaService = inject(MembresiaService);
  asistencias: Asistencia[] = []; sociosElegibles: Socio[] = []; socioId = ''; observacion = ''; fecha = this.fechaHoy();
  cargando = false; guardando = false; error = ''; mensaje = '';
  ngOnInit(): void { this.cargar(); }
  private fechaHoy(): string { const d = new Date(); return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`; }
  cargar(): void {
    this.cargando = true; this.error = '';
    forkJoin({ asistencias: this.asistenciaService.listar(this.fecha), socios: this.socioService.obtenerSocios(), membresias: this.membresiaService.obtenerMembresias() }).subscribe({
      next: ({ asistencias, socios, membresias }) => { this.asistencias = asistencias ?? []; const ids = new Set(membresias.filter(m => m.estado === 'ACTIVA').map(m => m.socioId)); this.sociosElegibles = socios.filter(s => s.estado?.toUpperCase() === 'ACTIVO' && ids.has(s.id ?? '')); this.cargando = false; },
      error: () => { this.error = 'No fue posible cargar las asistencias. Verifica que el servidor esté disponible.'; this.cargando = false; }
    });
  }
  registrar(): void {
    if (!this.socioId || this.guardando) return; this.guardando = true; this.error = ''; this.mensaje = '';
    this.asistenciaService.registrar(this.socioId, this.observacion).subscribe({ next: () => { this.socioId = ''; this.observacion = ''; this.mensaje = 'Asistencia registrada.'; this.guardando = false; this.cargar(); }, error: err => { this.error = err.error?.detail || err.error?.message || 'No fue posible registrar la asistencia.'; this.guardando = false; } });
  }
  hora(fecha: string): string { return new Date(fecha).toLocaleTimeString('es-CO', { hour: '2-digit', minute: '2-digit' }); }
}

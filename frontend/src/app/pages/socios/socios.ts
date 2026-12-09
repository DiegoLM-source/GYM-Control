import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';

import { SocioService, Socio } from '../../services/socio';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-socios',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatTableModule,
    MatChipsModule
  ],
  templateUrl: './socios.html',
  styleUrl: './socios.scss'
})
export class SociosComponent implements OnInit {

  private socioService = inject(SocioService);
  private cdr = inject(ChangeDetectorRef);
  private auth = inject(AuthService);

  socios: Socio[] = [];
  sociosFiltrados: Socio[] = [];

  busqueda = '';
  cargando = false;
  error = '';

  mostrarFormulario = false;
  editando = false;
  guardando = false;

  formulario: Socio = this.nuevoSocio();

  get esAdministrador(): boolean {
    return this.auth.currentUser()?.rol === 'ADMINISTRADOR';
  }

  get columnas(): string[] {
    const columnas = ['documento', 'nombre', 'correo', 'telefono', 'estado'];
    return this.esAdministrador ? [...columnas, 'acciones'] : columnas;
  }

  ngOnInit(): void {
    this.cargarSocios();
  }

  nuevoSocio(): Socio {
    return {
      nombre: '',
      apellido: '',
      documento: '',
      correo: '',
      telefono: '',
      estado: 'ACTIVO'
    };
  }

  cargarSocios(): void {
    this.cargando = true;
    this.error = '';
    this.cdr.markForCheck();

    this.socioService.obtenerSocios().subscribe({
      next: (datos) => {
        this.socios = datos;
        this.filtrarSocios();
        this.cargando = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Error al cargar socios:', error);
        this.error = 'No fue posible cargar los socios.';
        this.cargando = false;
        this.cdr.markForCheck();
      }
    });
  }

  filtrarSocios(): void {
    const texto = this.busqueda.toLowerCase().trim();

    this.sociosFiltrados = this.socios.filter(socio =>
      `${socio.nombre} ${socio.apellido}`.toLowerCase().includes(texto) ||
      socio.documento.toLowerCase().includes(texto)
    );
  }

  abrirFormulario(): void {
    this.editando = false;
    this.formulario = this.nuevoSocio();
    this.mostrarFormulario = true;
  }

  editarSocio(socio: Socio): void {
    this.editando = true;
    this.formulario = { ...socio };
    this.mostrarFormulario = true;
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.formulario = this.nuevoSocio();
    this.editando = false;
    this.guardando = false;
  }

  guardarSocio(): void {
    if (
      !this.formulario.nombre.trim() ||
      !this.formulario.apellido.trim() ||
      !this.formulario.documento.trim() ||
      !this.formulario.correo.trim() ||
      !this.formulario.telefono.trim()
    ) {
      alert('Completa todos los campos del formulario.');
      return;
    }

    this.guardando = true;

    const operacion = this.editando && this.formulario.id
      ? this.socioService.actualizarSocio(
          this.formulario.id,
          this.formulario
        )
      : this.socioService.registrarSocio(this.formulario);

    operacion.subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarSocios();
      },
      error: (error) => {
        console.error('Error al guardar socio:', error);

        this.guardando = false;

        alert(
          error.error?.message ||
          'No fue posible guardar el socio. Verifica que el documento no esté registrado.'
        );

        this.cdr.markForCheck();
      }
    });
  }

  eliminarSocio(socio: Socio): void {
    if (!socio.id) {
      alert('No se encontró el identificador del socio.');
      return;
    }

    const confirmar = confirm(
      `¿Estás seguro de eliminar al socio ${socio.nombre} ${socio.apellido}?`
    );

    if (!confirmar) {
      return;
    }

    this.socioService.eliminarSocio(socio.id).subscribe({
      next: () => {
        this.cargarSocios();
      },
      error: (error) => {
        console.error('Error al eliminar socio:', error);
        alert('No fue posible eliminar el socio.');
      }
    });
  }

  get sociosActivos(): number {
    return this.socios.filter(
      socio => socio.estado?.toUpperCase() === 'ACTIVO'
    ).length;
  }
}
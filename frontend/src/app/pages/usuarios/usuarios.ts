import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { AuthService, RolUsuario, Usuario } from '../../services/auth';
import { Socio, SocioService } from '../../services/socio';
import { UsuariosAdminService } from '../../services/usuarios-admin';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './usuarios.html',
  styleUrl: './usuarios.scss',
})
export class UsuariosComponent implements OnInit {
  private readonly service = inject(UsuariosAdminService);
  private readonly socioService = inject(SocioService);
  private readonly cdr = inject(ChangeDetectorRef);
  readonly auth = inject(AuthService);

  usuarios: Usuario[] = [];
  sociosSinCuenta: Socio[] = [];
  cargando = false;
  guardando = false;
  modalAbierto = false;
  socioParaHabilitar: Socio | null = null;
  passwordSocio = '';
  usuarioParaPassword: Usuario | null = null;
  passwordUsuario = '';
  usuarioParaRol: Usuario | null = null;
  rolUsuario: RolUsuario = 'TRABAJADOR';
  error = '';
  mensaje = '';
  formulario = this.nuevoFormulario();

  ngOnInit(): void {
    this.cargar();
  }

  nuevoFormulario(): {
    nombre: string;
    correo: string;
    password: string;
    rol: Extract<RolUsuario, 'TRABAJADOR' | 'ADMINISTRADOR'>;
  } {
    return { nombre: '', correo: '', password: '', rol: 'TRABAJADOR' };
  }

  cargar(): void {
    this.cargando = true;
    this.cdr.markForCheck();
    forkJoin({
      usuarios: this.service.listar(),
      socios: this.socioService.obtenerSocios(),
    }).subscribe({
      next: ({ usuarios, socios }) => {
        this.usuarios = usuarios;
        const correosConCuenta = new Set(
          usuarios.map((usuario) => usuario.correo.trim().toLowerCase()),
        );
        const sociosConCuenta = new Set(
          usuarios.map((usuario) => usuario.socioId).filter((id): id is string => !!id),
        );
        const cantidadPorCorreo = new Map<string, number>();
        for (const socio of socios) {
          const correo = socio.correo?.trim().toLowerCase();
          if (correo) cantidadPorCorreo.set(correo, (cantidadPorCorreo.get(correo) ?? 0) + 1);
        }
        this.sociosSinCuenta = socios.filter((socio) => {
          const correo = socio.correo?.trim().toLowerCase();
          return !!socio.id
            && !!correo
            && !correosConCuenta.has(correo)
            && !sociosConCuenta.has(socio.id)
            && cantidadPorCorreo.get(correo) === 1;
        });
        this.cargando = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.error = 'No fue posible cargar las cuentas y fichas de socios.';
        this.cargando = false;
        this.cdr.markForCheck();
      },
    });
  }

  crear(): void {
    if (this.guardando) return;
    this.guardando = true;
    this.error = '';
    this.service.crear(this.formulario).subscribe({
      next: () => {
        this.modalAbierto = false;
        this.formulario = this.nuevoFormulario();
        this.mensaje = 'Cuenta creada correctamente.';
        this.guardando = false;
        this.cargar();
        this.cdr.markForCheck();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No fue posible crear la cuenta.';
        this.guardando = false;
        this.cdr.markForCheck();
      },
    });
  }

  abrirHabilitarCuentaSocio(socio: Socio): void {
    this.error = '';
    this.passwordSocio = '';
    this.socioParaHabilitar = socio;
  }

  cerrarHabilitarCuentaSocio(): void {
    if (this.guardando) return;
    this.socioParaHabilitar = null;
    this.passwordSocio = '';
    this.error = '';
  }

  habilitarCuentaSocio(): void {
    if (!this.socioParaHabilitar?.id || this.guardando) return;
    this.guardando = true;
    this.error = '';
    this.service.habilitarCuentaSocio(
      this.socioParaHabilitar.id,
      this.passwordSocio,
    ).subscribe({
      next: () => {
        this.socioParaHabilitar = null;
        this.passwordSocio = '';
        this.mensaje = 'Acceso de socio habilitado. Puede iniciar sesión con su correo.';
        this.guardando = false;
        this.cargar();
        this.cdr.markForCheck();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No fue posible habilitar el acceso del socio.';
        this.guardando = false;
        this.cdr.markForCheck();
      },
    });
  }

  cambiarEstado(usuario: Usuario): void {
    if (!usuario.id || usuario.id === this.auth.currentUser()?.id) return;
    this.service.cambiarEstado(usuario.id, !usuario.activo).subscribe({
      next: () => {
        this.mensaje = usuario.activo ? 'Cuenta desactivada.' : 'Cuenta activada.';
        this.cargar();
        this.cdr.markForCheck();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No fue posible cambiar el estado de la cuenta.';
        this.cdr.markForCheck();
      },
    });
  }

  abrirRestablecerPassword(usuario: Usuario): void {
    this.usuarioParaPassword = usuario;
    this.passwordUsuario = '';
    this.error = '';
  }

  restablecerPassword(): void {
    if (!this.usuarioParaPassword || this.guardando) return;
    this.guardando = true;
    this.error = '';
    this.service.restablecerPassword(this.usuarioParaPassword.id, this.passwordUsuario).subscribe({
      next: () => {
        this.usuarioParaPassword = null;
        this.passwordUsuario = '';
        this.guardando = false;
        this.mensaje = 'Contraseña restablecida correctamente.';
        this.cdr.markForCheck();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail || error.error?.message || 'No fue posible restablecer la contraseña.';
        this.guardando = false;
        this.cdr.markForCheck();
      },
    });
  }

  abrirCambiarRol(usuario: Usuario): void {
    this.usuarioParaRol = usuario;
    this.rolUsuario = usuario.rol === 'SOCIO' ? 'TRABAJADOR' : usuario.rol;
    this.error = '';
  }

  cambiarRol(): void {
    if (!this.usuarioParaRol || this.guardando) return;
    this.guardando = true;
    this.service.cambiarRol(this.usuarioParaRol.id, this.rolUsuario).subscribe({
      next: () => {
        this.usuarioParaRol = null;
        this.guardando = false;
        this.mensaje = 'Rol actualizado correctamente.';
        this.cargar();
        this.cdr.markForCheck();
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail || error.error?.message || 'No fue posible cambiar el rol.';
        this.guardando = false;
        this.cdr.markForCheck();
      },
    });
  }

  nombreRol(rol: RolUsuario): string {
    return {
      SOCIO: 'Socio',
      TRABAJADOR: 'Trabajador',
      ADMINISTRADOR: 'Administrador',
    }[rol];
  }
}

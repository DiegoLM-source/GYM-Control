import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService, RegistroSocio } from '../../services/auth';

@Component({
  selector: 'app-registro',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './registro.html',
  styleUrl: './auth.scss',
})
export class RegistroComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  formulario: RegistroSocio = {
    nombre: '',
    apellido: '',
    documento: '',
    correo: '',
    telefono: '',
    password: '',
  };
  error = '';
  enviando = false;

  registrar(): void {
    if (this.enviando) return;
    this.enviando = true;
    this.error = '';
    this.auth.register(this.formulario).subscribe({
      next: () => {
        void this.router.navigateByUrl('/mi-cuenta');
      },
      error: (error: { error?: { detail?: string; message?: string } }) => {
        this.error = error.error?.detail
          || error.error?.message
          || 'No se pudo completar el registro. Revisa los datos e inténtalo de nuevo.';
        this.enviando = false;
      },
      complete: () => {
        this.enviando = false;
      },
    });
  }
}

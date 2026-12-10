import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './auth.scss',
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  correo = '';
  password = '';
  error = '';
  enviando = false;

  iniciarSesion(): void {
    if (this.enviando) return;
    this.enviando = true;
    this.error = '';
    this.auth.login(this.correo, this.password).subscribe({
      next: () => {
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
        const destino = returnUrl?.startsWith('/') && !returnUrl.startsWith('//')
          ? returnUrl
          : this.auth.defaultRoute();
        void this.router.navigateByUrl(destino);
      },
      error: (error: { name?: string; error?: { detail?: string; message?: string } }) => {
        this.error = error.name === 'TimeoutError'
          ? 'El servidor tardó demasiado en responder. Inténtalo de nuevo.'
          : error.error?.detail
            || error.error?.message
            || 'No se pudo iniciar sesión. Revisa tus datos e inténtalo de nuevo.';
        this.enviando = false;
      },
      complete: () => {
        this.enviando = false;
      },
    });
  }
}

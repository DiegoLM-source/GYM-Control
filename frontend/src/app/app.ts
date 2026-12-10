import { Component, HostListener, inject } from '@angular/core';
import {
  RouterOutlet,
  RouterLink,
  RouterLinkActive
} from '@angular/router';
import { Router } from '@angular/router';

import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { AuthService, RolUsuario } from './services/auth';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatToolbarModule,
    MatIconModule,
    MatButtonModule,
    MatListModule
  ],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  darkMode = false;
  sidenavOpened = true;
  isMobile = false;
  settingsOpen = false;

  constructor() {
    if (typeof window !== 'undefined') {
      this.darkMode = window.localStorage.getItem('gym.dark-mode') === 'true';
      this.isMobile = window.innerWidth <= 700;
      this.sidenavOpened = !this.isMobile;
    }
  }

  private readonly allMenuItems: Array<{
    icon: string;
    label: string;
    route: string;
    roles: RolUsuario[];
  }> = [
    { icon: 'dashboard', label: 'Dashboard', route: '/dashboard', roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
    { icon: 'people', label: 'Socios', route: '/socios', roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
    { icon: 'sell', label: 'Planes', route: '/planes', roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
    { icon: 'card_membership', label: 'Membresías', route: '/membresias', roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
    { icon: 'payments', label: 'Pagos', route: '/pagos', roles: ['ADMINISTRADOR'] },
    { icon: 'event_available', label: 'Asistencia', route: '/asistencia', roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
    { icon: 'fitness_center', label: 'Entrenadores', route: '/entrenadores', roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
    { icon: 'manage_accounts', label: 'Usuarios', route: '/usuarios', roles: ['ADMINISTRADOR'] },
    { icon: 'account_circle', label: 'Mi cuenta', route: '/mi-cuenta', roles: ['SOCIO'] },
  ];

  get menuItems() {
    const role = this.auth.currentUser()?.rol;
    return this.allMenuItems.filter((item) => role && item.roles.includes(role));
  }

  get currentUser() {
    return this.auth.currentUser();
  }

  get roleLabel(): string {
    switch (this.currentUser?.rol) {
      case 'SOCIO': return 'Socio';
      case 'TRABAJADOR': return 'Trabajador';
      case 'ADMINISTRADOR': return 'Administrador';
      default: return '';
    }
  }

  get pageContextTitle(): string {
    return this.currentUser?.rol === 'SOCIO'
      ? 'Portal del socio'
      : 'Panel de administración';
  }

  toggleTheme(): void {
    this.darkMode = !this.darkMode;
    if (typeof window !== 'undefined') {
      window.localStorage.setItem('gym.dark-mode', String(this.darkMode));
    }
  }

  toggleSidenav(): void {
    this.sidenavOpened = !this.sidenavOpened;
  }

  abrirConfiguracion(): void {
    this.settingsOpen = true;
  }

  cerrarConfiguracion(): void {
    this.settingsOpen = false;
  }

  @HostListener('window:resize')
  onResize(): void {
    this.isMobile = window.innerWidth <= 700;
    this.sidenavOpened = !this.isMobile;
  }

  cerrarSesion(): void {
    this.auth.logout();
    void this.router.navigateByUrl('/login');
  }
}

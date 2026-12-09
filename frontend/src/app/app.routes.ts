import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { SociosComponent } from './pages/socios/socios';
import { PlanesComponent } from './pages/planes/planes';
import { MembresiasComponent } from './pages/membresias/membresias';
import { PagosComponent } from './pages/pagos/pagos';
import { AsistenciaComponent } from './pages/asistencia/asistencia';
import { EntrenadoresComponent } from './pages/entrenadores/entrenadores';
import { LoginComponent } from './pages/auth/login';
import { RegistroComponent } from './pages/auth/registro';
import { MiCuentaComponent } from './pages/mi-cuenta/mi-cuenta';
import { UsuariosComponent } from './pages/usuarios/usuarios';
import { authGuard, guestGuard } from './services/auth-guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent, canActivate: [guestGuard] },
  { path: 'registro', component: RegistroComponent, canActivate: [guestGuard] },
  {
    path: 'mi-cuenta',
    component: MiCuentaComponent,
    canActivate: [authGuard],
    data: { roles: ['SOCIO'] },
  },
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
  },
  {
    path: 'socios',
    component: SociosComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
  },
  {
    path: 'planes',
    component: PlanesComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
  },
  {
    path: 'membresias',
    component: MembresiasComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
  },
  {
    path: 'pagos',
    component: PagosComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMINISTRADOR'] },
  },
  {
    path: 'asistencia',
    component: AsistenciaComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
  },
  {
    path: 'entrenadores',
    component: EntrenadoresComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMINISTRADOR', 'TRABAJADOR'] },
  },
  {
    path: 'usuarios',
    component: UsuariosComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMINISTRADOR'] },
  },
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },
  {
    path: '**',
    redirectTo: 'dashboard'
  }
];

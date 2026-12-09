import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { DashboardComponent } from './dashboard';
import { SocioService } from '../../services/socio';
import { MembresiaService } from '../../services/membresia';
import { AsistenciaService } from '../../services/asistencia';
import { PagoService } from '../../services/pago';
import { AuthService } from '../../services/auth';

describe('Dashboard', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [
        {
          provide: SocioService,
          useValue: {
            obtenerSocios: () => of([
              { estado: 'ACTIVO' },
              { estado: 'INACTIVO' },
            ]),
          },
        },
        {
          provide: MembresiaService,
          useValue: {
            obtenerMembresias: () => of([
              { estado: 'ACTIVA' },
              { estado: 'PENDIENTE_PAGO' },
              { estado: 'VENCIDA' },
            ]),
          },
        },
        {
          provide: AsistenciaService,
          useValue: { listar: () => of([{}, {}]) },
        },
        {
          provide: PagoService,
          useValue: { obtenerPagos: () => of([{ valor: 12000 }, { valor: 8000 }]) },
        },
        {
          provide: AuthService,
          useValue: { currentUser: () => ({ rol: 'ADMINISTRADOR' }) },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should calculate the operational and payment metrics', () => {
    expect(component.totalSocios).toBe(2);
    expect(component.sociosActivos).toBe(1);
    expect(component.membresiasActivas).toBe(1);
    expect(component.membresiasPendientes).toBe(1);
    expect(component.membresiasVencidas).toBe(1);
    expect(component.asistenciasHoy).toBe(2);
    expect(component.totalRecaudado).toBe(20000);
  });
});

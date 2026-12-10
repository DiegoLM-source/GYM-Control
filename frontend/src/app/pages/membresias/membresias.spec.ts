import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AuthService } from '../../services/auth';
import { MembresiaService } from '../../services/membresia';
import { PlanService } from '../../services/plan';
import { SocioService } from '../../services/socio';
import { MembresiasComponent } from './membresias';

describe('MembresiasComponent', () => {
  let component: MembresiasComponent;
  let fixture: ComponentFixture<MembresiasComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MembresiasComponent],
      providers: [
        { provide: MembresiaService, useValue: { obtenerMembresias: () => of([]) } },
        { provide: SocioService, useValue: { obtenerSocios: () => of([]) } },
        { provide: PlanService, useValue: { obtenerPlanesActivos: () => of([]) } },
        { provide: AuthService, useValue: { currentUser: () => ({ rol: 'ADMINISTRADOR' }) } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(MembresiasComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('counts memberships waiting for simulated payment', () => {
    component.membresias = [
      {
        socioId: 'socio-1',
        nombreSocio: 'Ana García',
        documentoSocio: '12345',
        planId: 'plan-1',
        nombrePlan: 'Mensual',
        duracionDiasContratada: 30,
        fechaInicio: null,
        fechaVencimiento: null,
        precioContratado: 50000,
        estado: 'PENDIENTE_PAGO',
      },
    ];

    expect(component.membresiasPendientesPago).toBe(1);
  });

  it('counts a paid renewal that is waiting to start', () => {
    component.membresias = [
      {
        socioId: 'socio-1',
        nombreSocio: 'Ana García',
        documentoSocio: '12345',
        planId: 'plan-1',
        nombrePlan: 'Mensual',
        duracionDiasContratada: 30,
        fechaInicio: '2030-01-01',
        fechaVencimiento: '2030-01-30',
        precioContratado: 50000,
        estado: 'PROGRAMADA',
      },
    ];

    expect(component.membresiasProgramadas).toBe(1);
    expect(component.obtenerClaseEstado('PROGRAMADA')).toBe('estado-programada');
  });
});
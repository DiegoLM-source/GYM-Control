import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, ParamMap, Router, convertToParamMap } from '@angular/router';
import { BehaviorSubject, of } from 'rxjs';
import { MiCuentaService } from '../../services/mi-cuenta';
import { PlanService } from '../../services/plan';
import { MiCuentaComponent } from './mi-cuenta';

describe('MiCuentaComponent', () => {
  let component: MiCuentaComponent;
  let fixture: ComponentFixture<MiCuentaComponent>;
  let sectionParams: BehaviorSubject<ParamMap>;

  beforeEach(async () => {
    sectionParams = new BehaviorSubject(convertToParamMap({ section: 'ajustes' }));
    await TestBed.configureTestingModule({
      imports: [MiCuentaComponent],
      providers: [
        {
          provide: MiCuentaService,
          useValue: {
            perfil: () => of({
              nombre: 'Ana',
              apellido: 'García',
              documento: '12345',
              correo: 'ana@example.com',
              telefono: '',
              estado: 'ACTIVO',
            }),
            membresias: () => of([]),
            pagos: () => of([]),
            rutina: () => of(null),
          },
        },
        { provide: PlanService, useValue: { obtenerPlanesActivos: () => of([]) } },
        {
          provide: ActivatedRoute,
          useValue: { queryParamMap: sectionParams.asObservable() },
        },
        { provide: Router, useValue: { navigate: vi.fn().mockResolvedValue(true) } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(MiCuentaComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('opens the section selected by the settings link', () => {
    expect(component.seccion).toBe('ajustes');
  });

  it('shows an in-app notice during the seven days before expiration', () => {
    const vencimiento = new Date();
    vencimiento.setDate(vencimiento.getDate() + 7);
    const fecha = [
      vencimiento.getFullYear(),
      String(vencimiento.getMonth() + 1).padStart(2, '0'),
      String(vencimiento.getDate()).padStart(2, '0'),
    ].join('-');
    component.membresias = [
      {
        socioId: 'socio-1',
        nombreSocio: 'Ana García',
        documentoSocio: '12345',
        planId: 'plan-1',
        nombrePlan: 'Mensual',
        duracionDiasContratada: 30,
        fechaInicio: '2030-01-01',
        fechaVencimiento: fecha,
        precioContratado: 50000,
        estado: 'ACTIVA',
      },
    ];

    expect(component.avisos.some((aviso) => aviso.texto.includes('vence en 7 días'))).toBe(true);
  });

  it('uses a natural pay action while disclosing that no real charges are processed', async () => {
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
        precioContratado: 89900,
        estado: 'PENDIENTE_PAGO',
      },
    ];
    sectionParams.next(convertToParamMap({ section: 'resumen' }));
    await fixture.whenStable();
    fixture.detectChanges(false);

    expect(component.seccion).toBe('resumen');
    expect(component.cargando).toBe(false);
    expect(component.error).toBe('');
    const contenido = fixture.nativeElement.textContent as string;
    expect(contenido).toContain('Pagar ahora');
    expect(contenido).toContain('no procesa cobros reales');
    expect(contenido.toLowerCase()).not.toContain('simulad');
  });
});

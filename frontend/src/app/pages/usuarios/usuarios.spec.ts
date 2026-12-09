import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject } from 'rxjs';

import { AuthService, Usuario } from '../../services/auth';
import { Socio, SocioService } from '../../services/socio';
import { UsuariosAdminService } from '../../services/usuarios-admin';
import { UsuariosComponent } from './usuarios';

describe('UsuariosComponent', () => {
  let fixture: ComponentFixture<UsuariosComponent>;
  let usuarios$: Subject<Usuario[]>;
  let socios$: Subject<Socio[]>;

  beforeEach(async () => {
    usuarios$ = new Subject<Usuario[]>();
    socios$ = new Subject<Socio[]>();

    await TestBed.configureTestingModule({
      imports: [UsuariosComponent],
      providers: [
        {
          provide: UsuariosAdminService,
          useValue: { listar: () => usuarios$ },
        },
        {
          provide: SocioService,
          useValue: { obtenerSocios: () => socios$ },
        },
        {
          provide: AuthService,
          useValue: { currentUser: () => ({ id: 'admin-1', rol: 'ADMINISTRADOR' }) },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(UsuariosComponent);
    fixture.detectChanges();
  });

  it('renders the user and eligible member lists after asynchronous loading', async () => {
    usuarios$.next([
      {
        id: 'admin-1',
        nombre: 'Admin',
        correo: 'admin@example.test',
        rol: 'ADMINISTRADOR',
        activo: true,
      },
    ]);
    usuarios$.complete();
    socios$.next([
      {
        id: 'member-1',
        nombre: 'Sam',
        apellido: 'Example',
        documento: '12345',
        correo: 'member@example.test',
        telefono: '5550100',
        estado: 'ACTIVO',
      },
    ]);
    socios$.complete();

    await fixture.whenStable();

    const text = fixture.nativeElement.textContent as string;
    expect(text).not.toContain('Cargando usuarios');
    expect(text).toContain('admin@example.test');
    expect(text).toContain('member@example.test');
  });

  it('stops loading and displays an error when the requests fail', async () => {
    usuarios$.error(new Error('Request failed'));

    await fixture.whenStable();

    const text = fixture.nativeElement.textContent as string;
    expect(text).not.toContain('Cargando usuarios');
    expect(text).toContain('No fue posible cargar las cuentas y fichas de socios.');
  });
});

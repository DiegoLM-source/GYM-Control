import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { SociosComponent } from './socios';
import { SocioService } from '../../services/socio';
import { AuthService } from '../../services/auth';

describe('SociosComponent', () => {
  let component: SociosComponent;
  let fixture: ComponentFixture<SociosComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SociosComponent],
      providers: [
        { provide: SocioService, useValue: { obtenerSocios: () => of([]) } },
        { provide: AuthService, useValue: { currentUser: () => ({ rol: 'ADMINISTRADOR' }) } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(SociosComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

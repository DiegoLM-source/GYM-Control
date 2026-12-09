import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';

import { SocioService } from './socio';

describe('SocioService', () => {
  let service: SocioService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient()] });
    service = TestBed.inject(SocioService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

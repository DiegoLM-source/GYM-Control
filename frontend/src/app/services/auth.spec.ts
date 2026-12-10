import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { TimeoutError } from 'rxjs';
import { API_URL } from './api-url';
import { AuthService } from './auth';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('times out a login request that never receives a response', async () => {
    let receivedError: unknown;
    vi.useFakeTimers();
    try {
      service.login('socio@example.com', 'password-segura').subscribe({
        error: (error: unknown) => {
          receivedError = error;
        },
      });
      http.expectOne(`${API_URL}/auth/login`);

      await vi.advanceTimersByTimeAsync(90_000);

      expect(receivedError).toBeInstanceOf(TimeoutError);
    } finally {
      vi.useRealTimers();
    }
  });
});

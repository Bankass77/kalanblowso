import { TestBed } from '@angular/core/testing';
import { of, throwError, firstValueFrom } from 'rxjs';
import { authGuard } from './auth.guard';
import { AuthService } from './auth.service';

describe('authGuard', () => {
  it('allows when me() succeeds', async () => {
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: { me: () => of({}) } },
      ]
    });
    const result = await TestBed.runInInjectionContext(() => firstValueFrom(authGuard({} as any, { url: '/' } as any) as any));
    expect(result).toBeTrue();
  });

  it('redirects to BFF login when me() fails', async () => {
    const originalLocation = window.location;
    Object.defineProperty(window, 'location', { value: { href: '' }, writable: true, configurable: true });
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: { me: () => throwError(() => new Error('401')) } },
      ]
    });
    const result = await TestBed.runInInjectionContext(() => firstValueFrom(authGuard({} as any, { url: '/users' } as any) as any));
    expect(result).toBeFalse();
    expect(window.location.href).toContain('/bff/login?returnTo=%2Fusers');
    Object.defineProperty(window, 'location', { value: originalLocation, writable: true, configurable: true });
  });
});

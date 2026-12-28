import { TestBed } from '@angular/core/testing';
import { of, throwError, firstValueFrom } from 'rxjs';
import { authGuard, AUTH_REDIRECT } from './auth.guard';
import { AuthService } from './auth.service';

describe('authGuard', () => {
  it('allows when me() succeeds', async () => {
    const redirect = jasmine.createSpy('redirect');
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: { me: () => of({}) } },
        { provide: AUTH_REDIRECT, useValue: redirect },
      ]
    });
    const result = await TestBed.runInInjectionContext(() => firstValueFrom(authGuard({} as any, { url: '/' } as any) as any));
    expect(result).toBeTrue();
    expect(redirect).not.toHaveBeenCalled();
  });

  it('redirects to BFF login when me() fails', async () => {
    const redirect = jasmine.createSpy('redirect');
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: { me: () => throwError(() => new Error('401')) } },
        { provide: AUTH_REDIRECT, useValue: redirect },
      ]
    });
    const result = await TestBed.runInInjectionContext(() => firstValueFrom(authGuard({} as any, { url: '/users' } as any) as any));
    expect(result).toBeFalse();
    expect(redirect).toHaveBeenCalledWith('/bff/login?returnTo=%2Fusers');
  });
});

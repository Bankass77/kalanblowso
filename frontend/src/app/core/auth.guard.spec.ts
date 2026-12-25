import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError, firstValueFrom } from 'rxjs';
import { authGuard } from './auth.guard';
import { AuthService } from './auth.service';

describe('authGuard', () => {
  it('allows when me() succeeds', async () => {
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: { me: () => of({}) } },
        { provide: Router, useValue: { navigateByUrl: jasmine.createSpy('navigateByUrl') } },
      ]
    });
    const result = await TestBed.runInInjectionContext(() => firstValueFrom(authGuard({} as any, {} as any) as any));
    expect(result).toBeTrue();
  });

  it('redirects when me() fails', async () => {
    const router = { navigateByUrl: jasmine.createSpy('navigateByUrl') };
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: { me: () => throwError(() => new Error('401')) } },
        { provide: Router, useValue: router },
      ]
    });
    const result = await TestBed.runInInjectionContext(() => firstValueFrom(authGuard({} as any, {} as any) as any));
    expect(result).toBeFalse();
    expect(router.navigateByUrl).toHaveBeenCalledWith('/');
  });
});

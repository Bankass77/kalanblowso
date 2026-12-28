import { InjectionToken, inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from './auth.service';

export type RedirectFn = (url: string) => void;

export const AUTH_REDIRECT = new InjectionToken<RedirectFn>('AUTH_REDIRECT', {
  providedIn: 'root',
  factory: () => (url: string) => {
    window.location.href = url;
  }
});

export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const redirect = inject(AUTH_REDIRECT);
  return auth.me().pipe(
    map(() => true),
    catchError(() => {
      const returnTo = encodeURIComponent(state.url || '/');
      redirect(`/bff/login?returnTo=${returnTo}`);
      return of(false);
    })
  );
};

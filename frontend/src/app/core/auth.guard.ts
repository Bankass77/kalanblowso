import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  return auth.me().pipe(
    map(() => true),
    catchError(() => {
      const returnTo = encodeURIComponent(state.url || '/');
      window.location.href = `/bff/login?returnTo=${returnTo}`;
      return of(false);
    })
  );
};

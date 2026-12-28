import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, tap, throwError } from 'rxjs';
import { AUTH_REDIRECT } from './auth.guard';
import { AuthErrorStateService } from './auth-error-state.service';

const REDIRECT_MARKER_KEY = 'bff.auth.redirected';

let authRedirectInFlight = false;

/** Visible pour les tests: réinitialise l'état de redirection. */
export function resetAuthRedirectState(): void {
  authRedirectInFlight = false;
  try {
    window.sessionStorage.removeItem(REDIRECT_MARKER_KEY);
  } catch {
    // ignore (storage indisponible)
  }
}

function isBffRequest(url: string): boolean {
  return url.startsWith('/bff/') || url === '/bff';
}

function currentReturnTo(): string {
  const path = window.location.pathname || '/';
  const search = window.location.search || '';
  const hash = window.location.hash || '';
  return path + search + hash || '/';
}

function loginUrlForCurrentPage(): string {
  return `/bff/login?returnTo=${encodeURIComponent(currentReturnTo())}`;
}

function storage(): Storage | null {
  try {
    return window.sessionStorage;
  } catch {
    return null;
  }
}

function hasRedirectMarker(): boolean {
  try {
    return storage()?.getItem(REDIRECT_MARKER_KEY) === '1';
  } catch {
    return false;
  }
}

function setRedirectMarker(): void {
  try {
    storage()?.setItem(REDIRECT_MARKER_KEY, '1');
  } catch {
    // ignore
  }
}

function clearRedirectMarker(): void {
  try {
    storage()?.removeItem(REDIRECT_MARKER_KEY);
  } catch {
    // ignore
  }
}

export const authErrorInterceptor: HttpInterceptorFn = (req, next) => {
  if (!isBffRequest(req.url)) {
    return next(req);
  }

  const redirect = inject(AUTH_REDIRECT);
  const authErrorState = inject(AuthErrorStateService);

  return next(req).pipe(
    tap(() => {
      // Réponse /bff/* réussie = session valide : on réarme la protection.
      clearRedirectMarker();
      authRedirectInFlight = false;
      authErrorState.clear();
    }),
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse)) {
        return throwError(() => error);
      }

      if (error.status === 401) {
        if (!authRedirectInFlight && !hasRedirectMarker()) {
          authRedirectInFlight = true;
          setRedirectMarker();
          redirect(loginUrlForCurrentPage());
        } else {
          // Boucle détectée (retour de connexion suivi d'un 401) : pas de redirection.
          authErrorState.showSessionRefused(loginUrlForCurrentPage());
        }
        return throwError(() => error);
      }

      if (error.status === 403) {
        const body = (typeof error.error === 'object' && error.error !== null) ? { ...error.error } : {};
        const forbidden = new HttpErrorResponse({
          error: { ...body, message: 'Accès refusé', detail: 'Accès refusé' },
          headers: error.headers,
          status: 403,
          statusText: error.statusText || 'Forbidden',
          url: error.url || req.url,
        });
        return throwError(() => forbidden);
      }

      return throwError(() => error);
    })
  );
};

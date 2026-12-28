import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { authErrorInterceptor, resetAuthRedirectState } from './auth-error.interceptor';
import { AUTH_REDIRECT } from './auth.guard';
import { AuthErrorStateService } from './auth-error-state.service';

describe('authErrorInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let redirect: jasmine.Spy;
  let authErrorState: AuthErrorStateService;

  beforeEach(() => {
    redirect = jasmine.createSpy('redirect');
    resetAuthRedirectState();
    TestBed.configureTestingModule({
      providers: [
        { provide: AUTH_REDIRECT, useValue: redirect },
        provideHttpClient(withInterceptors([authErrorInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    authErrorState = TestBed.inject(AuthErrorStateService);
  });

  afterEach(() => {
    httpMock.verify();
    resetAuthRedirectState();
  });

  it('redirige une seule fois vers /bff/login?returnTo=<page> sur 401 /bff/*', () => {
    let status: number | undefined;
    http.get('/bff/api/users').subscribe({ error: (e) => (status = e.status) });

    const req = httpMock.expectOne('/bff/api/users');
    req.flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(status).toBe(401);
    expect(redirect).toHaveBeenCalledTimes(1);
    const target = redirect.calls.mostRecent().args[0] as string;
    expect(target.startsWith('/bff/login?returnTo=')).toBeTrue();
    const returnTo = decodeURIComponent(target.split('returnTo=')[1]);
    expect(returnTo).toContain('/');
  });

  it('ne redirige pas sur 403 et expose "Accès refusé" dans le champ lu par les écrans (error.detail)', () => {
    let status: number | undefined;
    let detail: string | undefined;
    let message: string | undefined;
    http.get('/bff/api/users').subscribe({
      error: (e) => {
        status = e.status;
        detail = e?.error?.detail;   // champ lu en priorité par les écrans
        message = e?.error?.message;
      },
    });

    const req = httpMock.expectOne('/bff/api/users');
    req.flush({ detail: 'forbidden' }, { status: 403, statusText: 'Forbidden' });

    expect(status).toBe(403);
    expect(detail).toBe('Accès refusé');
    expect(message).toBe('Accès refusé');
    expect(redirect).not.toHaveBeenCalled();
  });

  it('plusieurs 401 simultanés ne déclenchent qu\'une seule redirection', () => {
    let errors = 0;
    http.get('/bff/api/a').subscribe({ error: () => errors++ });
    http.get('/bff/api/b').subscribe({ error: () => errors++ });

    const reqs = httpMock.match((r) => r.url.startsWith('/bff/api/'));
    expect(reqs.length).toBe(2);
    reqs.forEach((r) => r.flush({}, { status: 401, statusText: 'Unauthorized' }));

    expect(errors).toBe(2);
    expect(redirect).toHaveBeenCalledTimes(1);
  });

  it('après un retour de connexion (marqueur sessionStorage), un 401 ne redirige plus et affiche le message avec lien', () => {
    let status: number | undefined;
    http.get('/bff/api/users').subscribe({ error: (e) => (status = e.status) });

    const req = httpMock.expectOne('/bff/api/users');
    // Simule le cas: une redirection a déjà eu lieu avant rechargement (marqueur posé).
    sessionStorage.setItem('bff.auth.redirected', '1');
    req.flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(status).toBe(401);
    expect(redirect).not.toHaveBeenCalled();
    const refused = authErrorState.sessionRefused();
    expect(refused).not.toBeNull();
    expect(refused?.message).toBe('Session refusée, reconnectez-vous');
    expect(refused?.loginUrl).toContain('/bff/login?returnTo=');
  });

  it('une réponse /bff/* réussie réarme la protection (efface le marqueur)', () => {
    sessionStorage.setItem('bff.auth.redirected', '1');

    http.get('/bff/session').subscribe();
    const ok = httpMock.expectOne('/bff/session');
    ok.flush({ authenticated: true, sub: 'u1' });

    expect(sessionStorage.getItem('bff.auth.redirected')).toBeNull();
    expect(authErrorState.sessionRefused()).toBeNull();
  });

  it('ne redirige pas pour une 401 hors /bff/*', () => {
    let status: number | undefined;
    http.get('/public/ping').subscribe({ error: (e) => (status = e.status) });

    const req = httpMock.expectOne('/public/ping');
    req.flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(status).toBe(401);
    expect(redirect).not.toHaveBeenCalled();
  });
});

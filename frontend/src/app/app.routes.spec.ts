import { TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { routes } from './app.routes';
import { roleGuard } from './core/role.guard';

describe('app routes', () => {
  it('users route is protected by roleGuard with ADMIN role', () => {
    const usersRoute = routes.find((r: any) => r.path === 'users') as any;
    expect(usersRoute).toBeDefined();
    expect(usersRoute.canActivate).toContain(roleGuard);
    expect(usersRoute.data['roles']).toContain('ADMIN');
  });

  it('classes route is protected by roleGuard with ADMIN and ENSEIGNANT roles', () => {
    const classesRoute = routes.find((r: any) => r.path === 'classes') as any;
    expect(classesRoute).toBeDefined();
    expect(classesRoute.canActivate).toContain(roleGuard);
    expect(classesRoute.data['roles']).toContain('ADMIN');
    expect(classesRoute.data['roles']).toContain('ENSEIGNANT');
  });

  it('grades route is protected by roleGuard with ADMIN and ENSEIGNANT roles', () => {
    const gradesRoute = routes.find((r: any) => r.path === 'grades') as any;
    expect(gradesRoute).toBeDefined();
    expect(gradesRoute.canActivate).toContain(roleGuard);
    expect(gradesRoute.data['roles']).toContain('ADMIN');
    expect(gradesRoute.data['roles']).toContain('ENSEIGNANT');
  });

  it('absences route is protected by roleGuard with ADMIN and ENSEIGNANT roles', () => {
    const absencesRoute = routes.find((r: any) => r.path === 'absences') as any;
    expect(absencesRoute).toBeDefined();
    expect(absencesRoute.canActivate).toContain(roleGuard);
    expect(absencesRoute.data['roles']).toContain('ADMIN');
    expect(absencesRoute.data['roles']).toContain('ENSEIGNANT');
  });
});

import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { roleGuard } from './role.guard';
import { RoleService } from './role.service';

describe('roleGuard', () => {
  let router: { navigateByUrl: jasmine.Spy };
  let roleService: RoleService;

  beforeEach(() => {
    router = { navigateByUrl: jasmine.createSpy('navigateByUrl') };
    roleService = new RoleService();
  });

  it('allows when user has required role', () => {
    roleService.setRole('ADMIN');
    TestBed.configureTestingModule({
      providers: [
        { provide: RoleService, useValue: roleService },
        { provide: Router, useValue: router },
      ],
    });
    const result = TestBed.runInInjectionContext(() =>
      roleGuard({ data: { roles: ['ADMIN'] } } as any, {} as any)
    );
    expect(result).toBeTrue();
  });

  it('blocks and redirects when user lacks required role', () => {
    roleService.setRole('ELEVE');
    TestBed.configureTestingModule({
      providers: [
        { provide: RoleService, useValue: roleService },
        { provide: Router, useValue: router },
      ],
    });
    const result = TestBed.runInInjectionContext(() =>
      roleGuard({ data: { roles: ['ADMIN'] } } as any, {} as any)
    );
    expect(result).toBeFalse();
    expect(router.navigateByUrl).toHaveBeenCalledWith('/unauthorized');
  });

  it('blocks when no role is set', () => {
    roleService.setRole(null);
    TestBed.configureTestingModule({
      providers: [
        { provide: RoleService, useValue: roleService },
        { provide: Router, useValue: router },
      ],
    });
    const result = TestBed.runInInjectionContext(() =>
      roleGuard({ data: { roles: ['ADMIN'] } } as any, {} as any)
    );
    expect(result).toBeFalse();
    expect(router.navigateByUrl).toHaveBeenCalledWith('/unauthorized');
  });
});

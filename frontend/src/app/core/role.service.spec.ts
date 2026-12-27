import { TestBed } from '@angular/core/testing';
import { RoleService } from './role.service';
import { RoleConfig } from './role-config';

describe('RoleService', () => {
  let service: RoleService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(RoleService);
  });

  it('returns ADMIN config with full permissions', () => {
    const config = service.getConfig('ADMIN');
    expect(config).not.toBeNull();
    expect(config!.title).toBe('Accueil administrateur');
    expect(config!.badge).toBe('ADMIN');
    expect(config!.permissions).toContain('users:create');
    expect(config!.permissions).toContain('users:delete');
    expect(config!.permissions).toContain('classes:create');
    expect(config!.permissions).toContain('grades:read');
    expect(config!.permissions).not.toContain('grades:create');
    expect(config!.permissions).toContain('absences:create');
  });

  it('returns ELEVE config with limited permissions', () => {
    const config = service.getConfig('ELEVE');
    expect(config).not.toBeNull();
    expect(config!.title).toBe('Accueil élève');
    expect(config!.badge).toBe('ÉLÈVE');
    expect(config!.permissions).toContain('timetables:read');
    expect(config!.permissions).not.toContain('users:create');
    expect(config!.permissions).not.toContain('grades:create');
  });

  it('returns PARENT config', () => {
    const config = service.getConfig('PARENT');
    expect(config).not.toBeNull();
    expect(config!.title).toBe('Accueil parent');
    expect(config!.badge).toBe('PARENT');
    expect(config!.permissions).toContain('timetables:read');
    expect(config!.permissions).not.toContain('grades:create');
  });

  it('returns ENSEIGNANT config', () => {
    const config = service.getConfig('ENSEIGNANT');
    expect(config).not.toBeNull();
    expect(config!.title).toBe('Accueil enseignant');
    expect(config!.badge).toBe('ENSEIGNANT');
    expect(config!.permissions).toContain('grades:create');
    expect(config!.permissions).toContain('absences:create');
  });

  it('returns VIE_SCOLAIRE config', () => {
    const config = service.getConfig('VIE_SCOLAIRE');
    expect(config).not.toBeNull();
    expect(config!.title).toBe('Accueil vie scolaire');
    expect(config!.badge).toBe('VIE SCOLAIRE');
    expect(config!.permissions).toContain('absences:create');
  });

  it('returns null for unknown role', () => {
    expect(service.getConfig('UNKNOWN')).toBeNull();
  });

  it('returns null for empty role', () => {
    expect(service.getConfig('')).toBeNull();
  });
});

import { TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { AppShellComponent } from './app-shell.component';
import { RoleService } from '../core/role.service';

describe('AppShellComponent', () => {
  let roleService: RoleService;

  beforeEach(async () => {
    roleService = new RoleService();
    await TestBed.configureTestingModule({
      imports: [AppShellComponent, RouterTestingModule],
      providers: [{ provide: RoleService, useValue: roleService }],
    }).compileComponents();
  });

  it('shows child selector when more than one child', () => {
    const fixture = TestBed.createComponent(AppShellComponent);
    fixture.componentInstance.user = {
      accountId: 'a', login: 'parent', role: 'PARENT',
      children: [
        { learnerId: 'l1', matricule: 'M1', actif: true },
        { learnerId: 'l2', matricule: 'M2', actif: true },
      ]
    };
    fixture.componentInstance.selectedLearnerId = 'l1';
    fixture.detectChanges();
    const select = fixture.nativeElement.querySelector('select');
    expect(select).not.toBeNull();
    expect(fixture.nativeElement.textContent).toContain('parent');
  });

  it('displays role-specific title for ADMIN', () => {
    const fixture = TestBed.createComponent(AppShellComponent);
    fixture.componentInstance.user = {
      accountId: 'a', login: 'admin@kalanblowso.ml', role: 'ADMIN',
      children: []
    };
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Accueil administrateur');
  });

  it('displays role-specific title for PARENT', () => {
    const fixture = TestBed.createComponent(AppShellComponent);
    fixture.componentInstance.user = {
      accountId: 'a', login: 'parent@kalanblowso.ml', role: 'PARENT',
      children: []
    };
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Accueil parent');
  });

  it('displays role-specific title for ELEVE', () => {
    const fixture = TestBed.createComponent(AppShellComponent);
    fixture.componentInstance.user = {
      accountId: 'a', login: 'eleve@kalanblowso.ml', role: 'ELEVE',
      children: []
    };
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Accueil élève');
  });

  it('separates email and role badge', () => {
    const fixture = TestBed.createComponent(AppShellComponent);
    fixture.componentInstance.user = {
      accountId: 'a', login: 'admin@kalanblowso.ml', role: 'ADMIN',
      children: []
    };
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('admin@kalanblowso.ml');
    expect(fixture.nativeElement.textContent).toContain('ADMIN');
  });
});

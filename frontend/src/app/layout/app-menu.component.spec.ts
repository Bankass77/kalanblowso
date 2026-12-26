import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AppMenuComponent } from './app-menu.component';
import { RouterTestingModule } from '@angular/router/testing';
import { RoleService } from '../core/role.service';

describe('AppMenuComponent', () => {
  let roleService: RoleService;

  beforeEach(async () => {
    roleService = new RoleService();
    await TestBed.configureTestingModule({
      imports: [AppMenuComponent, RouterTestingModule],
      providers: [{ provide: RoleService, useValue: roleService }],
    }).compileComponents();
  });

  it('generates menu from role config for ADMIN', () => {
    roleService.setRole('ADMIN');
    const fixture = TestBed.createComponent(AppMenuComponent);
    fixture.detectChanges();
    const links = fixture.nativeElement.querySelectorAll('a');
    expect(links.length).toBeGreaterThan(0);
    expect(fixture.nativeElement.textContent).toContain('Utilisateurs et rôles');
  });

  it('generates menu from role config for ELEVE', () => {
    roleService.setRole('ELEVE');
    const fixture = TestBed.createComponent(AppMenuComponent);
    fixture.detectChanges();
    const links = fixture.nativeElement.querySelectorAll('a');
    expect(links.length).toBeGreaterThan(0);
    expect(fixture.nativeElement.textContent).toContain('Mes données');
    expect(fixture.nativeElement.textContent).not.toContain('Utilisateurs et rôles');
  });

  it('shows no menu items for unknown role', () => {
    roleService.setRole('UNKNOWN');
    const fixture = TestBed.createComponent(AppMenuComponent);
    fixture.detectChanges();
    const links = fixture.nativeElement.querySelectorAll('a');
    expect(links.length).toBe(0);
  });
});

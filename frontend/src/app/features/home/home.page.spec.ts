import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { HomePage } from './home.page';
import { LearnerContextService } from '../../core/learner-context.service';
import { TimetableApi } from './timetable.api';
import { RoleService } from '../../core/role.service';

describe('HomePage', () => {
  let roleService: RoleService;

  beforeEach(async () => {
    localStorage.clear();
    roleService = new RoleService();
    await TestBed.configureTestingModule({
      imports: [HomePage],
      providers: [
        LearnerContextService,
        { provide: TimetableApi, useValue: { getDay: () => of([]) } },
        { provide: RoleService, useValue: roleService },
      ],
    }).compileComponents();
  });

  it('shows no cards when no user role is set', () => {
    roleService.setRole(null);
    const fixture = TestBed.createComponent(HomePage);
    fixture.componentInstance.user = null;
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelectorAll('app-dashboard-card').length).toBe(0);
  });

  it('shows only ELEVE cards for ELEVE role', () => {
    roleService.setRole('ELEVE');
    const fixture = TestBed.createComponent(HomePage);
    fixture.componentInstance.user = {
      accountId: 'a', login: 'eleve@kalanblowso.ml', role: 'ELEVE', children: []
    };
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const cards = el.querySelectorAll('app-dashboard-card');
    // ELEVE has 10 cards in config, all displayed
    expect(cards.length).toBe(10);
    expect(el.textContent).toContain('Emploi du temps');
    expect(el.textContent).toContain('Dernières notes');
  });

  it('shows all cards for ADMIN role', () => {
    roleService.setRole('ADMIN');
    const fixture = TestBed.createComponent(HomePage);
    fixture.componentInstance.user = {
      accountId: 'a', login: 'admin@kalanblowso.ml', role: 'ADMIN', children: []
    };
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const cards = el.querySelectorAll('app-dashboard-card');
    expect(cards.length).toBe(10);
    expect(el.textContent).toContain('Emploi du temps');
    expect(el.textContent).toContain('Jour');
    expect(el.textContent).toContain('Période');
  });

  it('shows PARENT cards with child selector context', () => {
    roleService.setRole('PARENT');
    const fixture = TestBed.createComponent(HomePage);
    fixture.componentInstance.user = {
      accountId: 'a', login: 'parent@kalanblowso.ml', role: 'PARENT',
      children: [{ learnerId: 'l1', matricule: 'M1', actif: true }]
    };
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const cards = el.querySelectorAll('app-dashboard-card');
    expect(cards.length).toBe(10);
  });
});

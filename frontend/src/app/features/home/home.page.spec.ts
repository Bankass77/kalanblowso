import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { HomePage } from './home.page';
import { LearnerContextService } from '../../core/learner-context.service';
import { TimetableApi } from '../timetable/timetable.api';
import { RoleService } from '../../core/role.service';

describe('HomePage', () => {
  let roleService: RoleService;

  beforeEach(async () => {
    localStorage.clear();
    roleService = new RoleService();
    await TestBed.configureTestingModule({
      imports: [HomePage],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        LearnerContextService,
        { provide: TimetableApi, useValue: { getDay: () => of([]) } },
        { provide: RoleService, useValue: roleService },
      ],
    }).compileComponents();
  });

  it('shows no cards when no user role is set', () => {
    roleService.setRole(null);
    const fixture = TestBed.createComponent(HomePage);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelectorAll('app-dashboard-card').length).toBe(0);
    expect(el.querySelectorAll('app-timetable-card').length).toBe(0);
  });

  it('shows ELEVE cards for ELEVE role', () => {
    roleService.setRole('ELEVE');
    const fixture = TestBed.createComponent(HomePage);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.textContent).toContain('Accueil élève');
    expect(el.textContent).toContain('Emploi du temps');
    expect(el.textContent).toContain('Notes');
    expect(el.querySelectorAll('app-timetable-card').length).toBe(1);
  });

  it('shows ADMIN cards for ADMIN role', () => {
    roleService.setRole('ADMIN');
    const fixture = TestBed.createComponent(HomePage);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.textContent).toContain('Accueil administrateur');
    expect(el.textContent).toContain('Utilisateurs');
    expect(el.textContent).toContain('Absences des enseignants');
    expect(el.querySelectorAll('app-dashboard-card').length).toBe(10);
  });

  it('shows PARENT cards for PARENT role', () => {
    roleService.setRole('PARENT');
    const fixture = TestBed.createComponent(HomePage);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.textContent).toContain('Accueil parent');
    expect(el.textContent).toContain('Absences et punitions');
    expect(el.querySelectorAll('app-timetable-card').length).toBe(1);
  });
});

import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TimetablePage } from './timetable.page';
import { RoleService } from '../../core/role.service';
import { LearnerContextService } from '../../core/learner-context.service';

describe('TimetablePage', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    localStorage.clear();
    const role = new RoleService();
    role.setRole('ADMIN');
    const learner = new LearnerContextService();
    await TestBed.configureTestingModule({
      imports: [TimetablePage],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: RoleService, useValue: role },
        { provide: LearnerContextService, useValue: learner }
      ]
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('charge les classes et l’emploi du temps en mode admin', async () => {
    const fixture = TestBed.createComponent(TimetablePage);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    // Classes chargées (appel HTTP async via ClassService.getClasses -> toPromise)
    const classesReq = httpMock.expectOne('/bff/home/classes');
    classesReq.flush([
    const classesReq = httpMock.expectOne('/bff/home/classes');
      { id: 'c1', codeClasse: '3A', niveauOrdre: 3, actif: true, anneeScolaire: '2026-2027' }
    ]);
    await fixture.whenStable();
    expect(component.classesLoaded).toBeTrue();
    expect(component.classes.length).toBe(1);

    // Sélection de la classe déclenche le chargement de la semaine
    component.selectedClassId = 'c1';
    component.onClassChange();
    const reqs = httpMock.match((r: any) => r.url.startsWith('/api/school-classes/c1/timetable'));
    expect(reqs.length).toBe(1);
    reqs[0].flush([]);
    expect(component.loading).toBeFalse();
  });

  it('n’affiche pas la gestion admin pour un élève', () => {
    const role = TestBed.inject(RoleService);
    role.setRole('ELEVE');
    const fixture = TestBed.createComponent(TimetablePage);
    fixture.detectChanges();

    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.week-nav')).toBeNull();
    expect(el.querySelector('app-timetable-card')).not.toBeNull();
  });
});

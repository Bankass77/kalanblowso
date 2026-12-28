import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { EnrollmentAdminComponent } from './enrollment-admin.component';

describe('EnrollmentAdminComponent', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EnrollmentAdminComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  function flushInit(fixture: any) {
    fixture.detectChanges(); // ngOnInit
    httpMock.expectOne('/bff/api/school-years').flush([{ id: 'sy1', libelle: '2026-2027', actif: true }]);
    httpMock.expectOne('/bff/api/learners').flush([{ id: 'l1', matricule: 'M1', nom: 'DOE', prenoms: 'Jane' }]);
    httpMock.expectOne('/bff/api/establishments').flush([{ id: 'e1', code: 'KB001', nom: 'College' }]);
  }

  it('charge les référentiels à l’init', () => {
    const fixture = TestBed.createComponent(EnrollmentAdminComponent);
    flushInit(fixture);
    const c = fixture.componentInstance;
    expect(c.schoolYears.length).toBe(1);
    expect(c.learners[0].matricule).toBe('M1');
    expect(c.establishments[0].code).toBe('KB001');
  });

  it('loadAll charge stats, inscriptions et classes', () => {
    const fixture = TestBed.createComponent(EnrollmentAdminComponent);
    flushInit(fixture);
    const c = fixture.componentInstance;
    c.schoolYearId = 'sy1';
    c.establishmentId = 'e1';
    c.loadAll();

    httpMock.expectOne('/bff/api/enrollments/stats?schoolYearId=sy1').flush([{ classId: 'c1', total: 2 }]);
    httpMock.expectOne('/bff/api/enrollments/stats/pending?schoolYearId=sy1').flush([{ classId: 'c1', total: 1 }]);
    httpMock.expectOne('/bff/api/enrollments/stats/sex?schoolYearId=sy1').flush([{ classId: 'c1', sex: 'F', total: 1 }]);
    httpMock.expectOne('/bff/api/enrollments?schoolYearId=sy1').flush([{ id: 'en1', learnerId: 'l1', schoolYearId: 'sy1', status: 'ACTIVE', dateInscription: '2026-09-01' }]);
    httpMock.expectOne('/bff/api/school-classes?establishmentId=e1&schoolYearId=sy1').flush([{ id: 'c1', codeClasse: '3A', niveauOrdre: 3, capacite: 32 }]);

    expect(c.validated[0].total).toBe(2);
    expect(c.pending[0].total).toBe(1);
    expect(c.enrollments[0].status).toBe('ACTIVE');
    expect(c.classes[0].codeClasse).toBe('3A');
    expect(c.loadingStats).toBeFalse();
  });

  it('confirmCreate ne crée pas si confirm annulé', () => {
    const fixture = TestBed.createComponent(EnrollmentAdminComponent);
    flushInit(fixture);
    const c = fixture.componentInstance;
    spyOn(window, 'confirm').and.returnValue(false);
    c.learnerId = 'l1'; c.schoolYearId = 'sy1';
    c.confirmCreate();
    httpMock.expectNone('/bff/api/enrollments');
  });

  it('confirmCreate poste le dossier puis recharge', () => {
    const fixture = TestBed.createComponent(EnrollmentAdminComponent);
    flushInit(fixture);
    const c = fixture.componentInstance;
    spyOn(window, 'confirm').and.returnValue(true);
    c.learnerId = 'l1'; c.schoolYearId = 'sy1'; c.establishmentId = 'e1';
    c.confirmCreate();

    const req = httpMock.expectOne('/bff/api/enrollments');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ learnerId: 'l1', schoolYearId: 'sy1' });
    req.flush({ status: 'PENDING' });

    // loadAll() triggered
    httpMock.expectOne('/bff/api/enrollments/stats?schoolYearId=sy1').flush([]);
    httpMock.expectOne('/bff/api/enrollments/stats/pending?schoolYearId=sy1').flush([]);
    httpMock.expectOne('/bff/api/enrollments/stats/sex?schoolYearId=sy1').flush([]);
    httpMock.expectOne('/bff/api/enrollments?schoolYearId=sy1').flush([]);
    httpMock.expectOne('/bff/api/school-classes?establishmentId=e1&schoolYearId=sy1').flush([]);

    expect(c.message).toContain('PENDING');
    expect(c.creating).toBeFalse();
  });

  it('validate poste la validation puis recharge', () => {
    const fixture = TestBed.createComponent(EnrollmentAdminComponent);
    flushInit(fixture);
    const c = fixture.componentInstance;
    c.schoolYearId = 'sy1'; c.establishmentId = 'e1';
    c.validate('en1');

    const req = httpMock.expectOne('/bff/api/enrollments/en1/validate');
    expect(req.request.method).toBe('POST');
    req.flush({});

    httpMock.expectOne('/bff/api/enrollments/stats?schoolYearId=sy1').flush([]);
    httpMock.expectOne('/bff/api/enrollments/stats/pending?schoolYearId=sy1').flush([]);
    httpMock.expectOne('/bff/api/enrollments/stats/sex?schoolYearId=sy1').flush([]);
    httpMock.expectOne('/bff/api/enrollments?schoolYearId=sy1').flush([]);
    httpMock.expectOne('/bff/api/school-classes?establishmentId=e1&schoolYearId=sy1').flush([]);

    expect(c.actionMessage).toContain('ACTIVE');
  });
});

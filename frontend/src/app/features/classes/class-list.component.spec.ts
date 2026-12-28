import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { ClassListComponent } from './class-list.component';
import { RoleService } from '../../core/role.service';

describe('ClassListComponent', () => {
  let fixture: ComponentFixture<ClassListComponent>;
  let httpMock: HttpTestingController;
  let roleService: RoleService;

  beforeEach(() => {
    localStorage.clear();
    roleService = new RoleService();
    roleService.setRole('ADMIN');
    TestBed.configureTestingModule({
      imports: [ClassListComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), { provide: RoleService, useValue: roleService }],
    });
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  function flushEstablishments(list: any[] = []) {
    const req = httpMock.expectOne('/bff/api/establishments');
    req.flush(list);
  }

  it('creates successfully', () => {
    fixture = TestBed.createComponent(ClassListComponent);
    fixture.detectChanges();
    flushEstablishments([]);
    expect(fixture).toBeDefined();
  });

  it('displays classes from service', async () => {
    fixture = TestBed.createComponent(ClassListComponent);
    fixture.detectChanges();
    flushEstablishments([]);
    const c = fixture.componentInstance;
    c.filters = { schoolYearId: 'sy1', establishmentId: 'etab1' };
    c.loadClasses();
    const req = httpMock.expectOne(r => r.url.includes('/bff/api/school-classes'));
    req.flush([{ id: '1', codeClasse: '3A', niveauOrdre: 3, capacite: 32, actif: true, programLevelId: null, etablissementId: 'etab1', schoolYearId: 'sy1' }]);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.textContent).toContain('3A');
  });

  it('startEdit/cancelEdit met à jour le formulaire', () => {
    fixture = TestBed.createComponent(ClassListComponent);
    fixture.detectChanges();
    flushEstablishments([]);
    const c = fixture.componentInstance;
    c.startEdit({ id: 'c1', codeClasse: '4B', niveauOrdre: 4, capacite: 30, actif: true, programLevelId: null, etablissementId: 'e1', schoolYearId: 'sy1' });
    expect(c.editingClassId).toBe('c1');
    expect(c.classForm.codeClasse).toBe('4B');
    c.cancelEdit();
    expect(c.editingClassId).toBeNull();
    expect(c.classForm.codeClasse).toBe('');
  });
});

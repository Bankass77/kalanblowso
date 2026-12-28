import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { AbsenceListComponent } from './absence-list.component';
import { RoleService } from '../../core/role.service';

describe('AbsenceListComponent', () => {
  let httpMock: HttpTestingController;
  beforeEach(async () => {
    localStorage.clear();
    const role = new RoleService();
    role.setRole('ADMIN');
    await TestBed.configureTestingModule({
      imports: [AbsenceListComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), { provide: RoleService, useValue: role }],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });
  afterEach(() => httpMock.verify());

  it('charge les absences à l’init (admin)', () => {
    const fixture = TestBed.createComponent(AbsenceListComponent);
    fixture.detectChanges();
    httpMock.expectOne('/bff/api/attendance').flush([]);
    httpMock.expectOne('/bff/api/establishments').flush([]);
    expect(fixture.componentInstance.absences).toEqual([]);
  });
});

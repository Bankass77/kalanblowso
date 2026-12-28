import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { SubjectListComponent } from './subject-list.component';
import { RoleService } from '../../core/role.service';

describe('SubjectListComponent', () => {
  let httpMock: HttpTestingController;
  beforeEach(async () => {
    localStorage.clear();
    const role = new RoleService();
    role.setRole('ADMIN');
    await TestBed.configureTestingModule({
      imports: [SubjectListComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), { provide: RoleService, useValue: role }],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });
  afterEach(() => httpMock.verify());

  it('charge les établissements à l’init', () => {
    const fixture = TestBed.createComponent(SubjectListComponent);
    fixture.detectChanges();
    httpMock.expectOne('/bff/api/establishments').flush([]);
    expect(fixture.componentInstance.establishmentsLoaded).toBeTrue();
  });
});

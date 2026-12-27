import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ClassListComponent } from './class-list.component';
import { ClassService } from './class.service';

describe('ClassListComponent', () => {
  let fixture: ComponentFixture<ClassListComponent>;
  let classService: jasmine.SpyObj<ClassService>;

  beforeEach(() => {
    classService = jasmine.createSpyObj('ClassService', ['getClasses']);
    classService.getClasses.and.returnValue(Promise.resolve([]));

    TestBed.configureTestingModule({
      imports: [ClassListComponent],
      providers: [{ provide: ClassService, useValue: classService }],
    });
  });

  it('creates successfully', () => {
    fixture = TestBed.createComponent(ClassListComponent);
    expect(fixture).toBeDefined();
  });

  it('displays classes from service', async () => {
    classService.getClasses.and.returnValue(
      Promise.resolve([{ id: '1', codeClasse: '3A', niveauOrdre: 3, actif: true, anneeScolaire: '2026-2027' }])
    );
    fixture = TestBed.createComponent(ClassListComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.textContent).toContain('3A');
  });
});

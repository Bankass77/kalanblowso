import { TestBed } from '@angular/core/testing';
import { HomePage } from './home.page';
import { LearnerContextService } from '../../core/learner-context.service';

describe('HomePage', () => {
  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [HomePage],
      providers: [LearnerContextService],
    }).compileComponents();
  });

  it('renders 10 dashboard cards and day/period toggle', () => {
    const fixture = TestBed.createComponent(HomePage);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelectorAll('app-dashboard-card').length).toBe(10);
    expect(el.textContent).toContain('Jour');
    expect(el.textContent).toContain('Période');
  });
});

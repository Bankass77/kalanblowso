import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DashboardCardComponent } from './dashboard-card.component';

describe('DashboardCardComponent', () => {
  let fixture: ComponentFixture<DashboardCardComponent>;
  let component: DashboardCardComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [DashboardCardComponent] }).compileComponents();
    fixture = TestBed.createComponent(DashboardCardComponent);
    component = fixture.componentInstance;
    component.title = 'Titre';
  });

  it('shows empty message', () => {
    component.empty = true;
    component.emptyMessage = 'Rien';
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Rien');
  });

  it('shows error and retry button', () => {
    component.error = 'Oups';
    fixture.detectChanges();
    const btn = fixture.nativeElement.querySelector('button');
    expect(fixture.nativeElement.textContent).toContain('Oups');
    expect(btn.textContent).toContain('Réessayer');
  });
});

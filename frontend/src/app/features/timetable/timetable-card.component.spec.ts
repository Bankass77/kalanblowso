import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { TimetableCardComponent } from './timetable-card.component';
import { TimetableApi } from './timetable.api';

describe('TimetableCardComponent', () => {
  it('renders slots after loading', async () => {
    await TestBed.configureTestingModule({
      imports: [TimetableCardComponent],
      providers: [{ provide: TimetableApi, useValue: { getDay: () => of([{ id:'1', startTime:'08:00', endTime:'09:00', subjectLabel:'Maths', teacherId:'t1', roomId:'S1', status:'PLANNED', movedNote:null }]) } }]
    }).compileComponents();
    const fixture = TestBed.createComponent(TimetableCardComponent);
    fixture.componentInstance.learnerId = 'l1';
    fixture.componentInstance.load();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Maths');
    expect(fixture.nativeElement.textContent).toContain('S1');
  });

  it('shows empty state when no slots', async () => {
    await TestBed.configureTestingModule({
      imports: [TimetableCardComponent],
      providers: [{ provide: TimetableApi, useValue: { getDay: () => of([]) } }]
    }).compileComponents();
    const fixture = TestBed.createComponent(TimetableCardComponent);
    fixture.componentInstance.learnerId = 'l1';
    fixture.componentInstance.load();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Aucun cours prévu pour cette date.');
  });

  it('shows error state', async () => {
    await TestBed.configureTestingModule({
      imports: [TimetableCardComponent],
      providers: [{ provide: TimetableApi, useValue: { getDay: () => throwError(() => new Error('boom')) } }]
    }).compileComponents();
    const fixture = TestBed.createComponent(TimetableCardComponent);
    fixture.componentInstance.learnerId = 'l1';
    fixture.componentInstance.load();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Impossible de charger');
  });

  it('formats selected date in French (2026-12-27 = dimanche)', async () => {
    await TestBed.configureTestingModule({
      imports: [TimetableCardComponent],
      providers: [{ provide: TimetableApi, useValue: { getDay: () => of([]) } }]
    }).compileComponents();
    const fixture = TestBed.createComponent(TimetableCardComponent);
    fixture.componentInstance.selectedDate = '2026-12-27';
    fixture.detectChanges();
    const label = fixture.componentInstance.selectedDateLabel;
    expect(label.toLowerCase()).toContain('dimanche');
    expect(label).toContain('27');
    expect(label.toLowerCase()).toContain('décembre');
    expect(label).toContain('2026');
  });
});

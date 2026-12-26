import { Component, Input, OnChanges, SimpleChanges, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardCardComponent } from '../../shared/dashboard-card.component';
import { TimetableApi } from './timetable.api';
import { TimetableSlot } from './timetable.model';

@Component({
  selector: 'app-timetable-card',
  standalone: true,
  imports: [CommonModule, DashboardCardComponent],
  template: `
    <app-dashboard-card title="Emploi du temps" [loading]="loading" [error]="error" [empty]="!loading && !error && slots.length === 0" emptyMessage="Pas de cours ce jour" (retry)="load()">
      <div class="tt">
        <p class="tt__demo" *ngIf="demo">Affichage de démonstration (aucun cours trouvé pour cette date).</p>
        <div class="tt__nav">
          <button type="button" (click)="shift(-1)" aria-label="Jour précédent">Préc.</button>
          <button type="button" (click)="goToday()" aria-label="Aujourd'hui">Aujourd'hui</button>
          <button type="button" (click)="shift(1)" aria-label="Jour suivant">Suiv.</button>
          <span class="tt__date" aria-label="Date sélectionnée">{{ selectedDate }}</span>
        </div>
        <ul class="tt__list">
          <li *ngFor="let slot of slots" class="tt__item" [class.tt__item--cancelled]="slot.status==='CANCELLED'" [class.tt__item--moved]="slot.status==='MOVED'" [class.tt__item--current]="isCurrent(slot)" [class.tt__item--next]="isNext(slot)">
            <div class="tt__time">{{ slot.startTime }} - {{ slot.endTime }}</div>
            <div class="tt__main">
              <div class="tt__subject">{{ slot.subjectLabel }}</div>
              <div class="tt__meta">
                <span>Salle {{ slot.roomId }}</span>
                <span *ngIf="slot.teacherId">Enseignant {{ slot.teacherId }}</span>
              </div>
              <div class="tt__status" *ngIf="slot.status==='CANCELLED'">Annulé</div>
              <div class="tt__status" *ngIf="slot.status==='MOVED'">Déplacé<span *ngIf="slot.movedNote"> — {{ slot.movedNote }}</span></div>
            </div>
          </li>
        </ul>
      </div>
    </app-dashboard-card>
  `,
  styles: [`
    .tt__nav { display:flex; gap:8px; align-items:center; margin-bottom:12px; flex-wrap:wrap; }
    .tt__nav button { min-height:44px; min-width:44px; padding:8px 10px; }
    .tt__date { font-size:0.9rem; color:#444; }
    .tt__list { list-style:none; margin:0; padding:0; display:grid; gap:8px; }
    .tt__item { display:grid; grid-template-columns: 110px 1fr; gap:8px; padding:8px; border:1px solid #eee; border-radius:6px; }
    .tt__item--cancelled { opacity:0.7; text-decoration: line-through; }
    .tt__item--moved { border-color:#d97706; }
    .tt__item--current { border-color:#1f5eff; background:#eef4ff; }
    .tt__item--next { border-color:#0f766e; }
    .tt__time { font-weight:600; }
    .tt__meta { font-size:0.9rem; color:#444; display:flex; gap:12px; flex-wrap:wrap; }
    .tt__status { font-size:0.9rem; margin-top:4px; }
    .tt__demo { margin:0 0 10px; font-size:0.9rem; color:#666; }
  `]
})
export class TimetableCardComponent implements OnChanges {
  private readonly api = inject(TimetableApi);
  @Input() learnerId: string | null = null;

  selectedDate = this.today();
  slots: TimetableSlot[] = [];
  loading = false;
  error: string | null = null;

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['learnerId']) this.load();
  }

  demo = false;
  private readonly demoSlots: TimetableSlot[] = [
    { id: 'demo-1', startTime: '08:00', endTime: '10:00', subjectLabel: 'Mathématiques', roomId: 'S101', teacherId: 'Prof. Diallo', status: 'PLANNED', movedNote: null },
    { id: 'demo-2', startTime: '10:15', endTime: '12:15', subjectLabel: 'Français', roomId: 'S102', teacherId: 'Prof. Keita', status: 'PLANNED', movedNote: null },
    { id: 'demo-3', startTime: '14:00', endTime: '15:00', subjectLabel: 'Anglais', roomId: 'S103', teacherId: null, status: 'MOVED', movedNote: 'Salle S201' },
  ];

  load(): void {
    if (!this.learnerId) { this.slots = this.demoSlots; this.demo = true; return; }
    this.loading = true;
    this.error = null;
    this.demo = false;
    this.api.getDay(this.learnerId, this.selectedDate).subscribe({
      next: slots => {
        this.slots = slots.length ? slots : this.demoSlots;
        this.demo = slots.length === 0;
        this.loading = false;
      },
      error: () => { this.slots = this.demoSlots; this.demo = true; this.loading = false; }
    });
  }

  shift(days: number): void {
    const d = new Date(this.selectedDate + 'T00:00:00');
    d.setDate(d.getDate() + days);
    this.selectedDate = d.toISOString().slice(0, 10);
    this.load();
  }

  goToday(): void { this.selectedDate = this.today(); this.load(); }

  isCurrent(slot: TimetableSlot): boolean {
    if (this.selectedDate !== this.today() || slot.status === 'CANCELLED') return false;
    const now = this.nowMinutes();
    return this.toMinutes(slot.startTime) <= now && now < this.toMinutes(slot.endTime);
  }

  isNext(slot: TimetableSlot): boolean {
    if (this.selectedDate !== this.today() || slot.status === 'CANCELLED') return false;
    const now = this.nowMinutes();
    const start = this.toMinutes(slot.startTime);
    if (start <= now) return false;
    const future = this.slots.filter(s => s.status !== 'CANCELLED' && this.toMinutes(s.startTime) > now);
    return future.length > 0 && future[0].id === slot.id;
  }

  private toMinutes(t: string): number { const [h,m] = t.split(':').map(Number); return h*60+m; }
  private nowMinutes(): number { const n = new Date(); return n.getHours()*60 + n.getMinutes(); }
  private today(): string { return new Date().toISOString().slice(0,10); }
}

import { Component, Input, OnChanges, SimpleChanges, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { TagModule } from 'primeng/tag';
import { DashboardCardComponent } from '../../shared/dashboard-card.component';
import { TimetableApi } from './timetable.api';
import { TimetableSlot } from './timetable.model';

@Component({
  selector: 'app-timetable-card',
  standalone: true,
  imports: [CommonModule, ButtonModule, TagModule, DashboardCardComponent],
  template: `
    <app-dashboard-card [title]="showTitle ? 'Emploi du temps' : ''" [loading]="loading" [error]="error" [empty]="!loading && !error && slots.length === 0" [emptyMessage]="emptyMessage" (retry)="load()">
      <div class="tt">
        <div class="tt__nav">
          <p-button icon="pi pi-chevron-left" label="Préc." severity="secondary" size="small" [text]="true" (onClick)="shift(-1)" />
          <p-button label="Aujourd'hui" severity="secondary" size="small" [outlined]="true" (onClick)="goToday()" />
          <p-button icon="pi pi-chevron-right" iconPos="right" label="Suiv." severity="secondary" size="small" [text]="true" (onClick)="shift(1)" />
          <span class="tt__date">{{ selectedDateLabel }}</span>
        </div>
        <ul class="tt__list" *ngIf="slots.length > 0">
          <li *ngFor="let slot of slots" class="tt__item" [class.tt__item--cancelled]="slot.status==='CANCELLED'" [class.tt__item--moved]="slot.status==='MOVED'" [class.tt__item--current]="isCurrent(slot)" [class.tt__item--next]="isNext(slot)">
            <div class="tt__time">{{ slot.startTime }} - {{ slot.endTime }}</div>
            <div class="tt__main">
              <div class="tt__subject">{{ slot.subjectLabel }}</div>
              <div class="tt__meta">
                <span><i class="pi pi-map-marker" style="font-size:12px"></i> Salle {{ slot.roomId }}</span>
                <span *ngIf="slot.teacherId"><i class="pi pi-user" style="font-size:12px"></i> {{ slot.teacherId }}</span>
              </div>
              <div class="tt__status" *ngIf="slot.status==='CANCELLED'"><p-tag value="Annulé" severity="danger" /></div>
              <div class="tt__status" *ngIf="slot.status==='MOVED'"><p-tag value="Déplacé" severity="warn" /><span *ngIf="slot.movedNote" class="tt__note"> — {{ slot.movedNote }}</span></div>
            </div>
          </li>
        </ul>
      </div>
    </app-dashboard-card>
  `,
  styles: [`
    .tt { min-width: 0; }
    .tt__nav { display:flex; gap:6px; align-items:center; margin-bottom:12px; flex-wrap:wrap; }
    .tt__date { font-size:13px; color:#6b7280; margin-left:8px; font-weight:500; text-transform: capitalize; min-width: 0; overflow-wrap: anywhere; }
    .tt__list { list-style:none; margin:0; padding:0; display:grid; gap:8px; }
    .tt__item { display:grid; grid-template-columns: 110px 1fr; gap:10px; padding:10px 12px; border:1px solid #e5e7eb; border-radius:8px; background:#fff; min-width:0; }
    .tt__main { min-width:0; overflow-wrap:anywhere; }
    @media (max-width: 640px) {
      .tt__item { grid-template-columns: 1fr; gap:4px; }
      .tt__date { margin-left:0; width:100%; }
    }
    .tt__item--cancelled { opacity:0.65; }
    .tt__item--cancelled .tt__subject, .tt__item--cancelled .tt__time { text-decoration: line-through; }
    .tt__item--moved { border-color:#f59e0b; background:#fffbeb; }
    .tt__item--current { border-color:#3b82f6; background:#eff6ff; }
    .tt__item--next { border-color:#14b8a6; }
    .tt__time { font-weight:600; font-size:13px; color:#374151; }
    .tt__subject { font-weight:600; font-size:14px; }
    .tt__meta { font-size:12px; color:#6b7280; display:flex; gap:12px; flex-wrap:wrap; margin-top:4px; }
    .tt__status { margin-top:6px; display:flex; align-items:center; gap:8px; }
    .tt__note { font-size:12px; color:#92400e; }
  `]
})
export class TimetableCardComponent implements OnChanges {
  private readonly api = inject(TimetableApi);
  @Input() learnerId: string | null = null;
  @Input() noLearnerMessage = 'Aucun élève sélectionné.';
  @Input() showTitle = true;

  selectedDate = this.today();
  slots: TimetableSlot[] = [];
  loading = false;
  error: string | null = null;

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['learnerId']) this.load();
  }

  get selectedDateLabel(): string {
    const d = new Date(this.selectedDate + 'T00:00:00');
    return d.toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
  }

  get emptyMessage(): string {
    if (!this.learnerId) return this.noLearnerMessage;
    return 'Aucun cours prévu pour cette date.';
  }

  load(): void {
    if (!this.learnerId) { this.slots = []; this.loading = false; this.error = null; return; }
    this.loading = true;
    this.error = null;
    this.api.getDay(this.learnerId, this.selectedDate).subscribe({
      next: slots => {
        this.slots = slots;
        this.loading = false;
      },
      error: () => { this.slots = []; this.loading = false; this.error = "Impossible de charger l'emploi du temps."; }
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

  private toMinutes(t: string): number { const [h, m] = t.split(':').map(Number); return h * 60 + m; }
  private nowMinutes(): number { const n = new Date(); return n.getHours() * 60 + n.getMinutes(); }
  private today(): string { return new Date().toISOString().slice(0, 10); }
}

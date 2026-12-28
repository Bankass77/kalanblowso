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
  templateUrl: './timetable-card.component.html',
  styleUrl: './timetable-card.component.scss'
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

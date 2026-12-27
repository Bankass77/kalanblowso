import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-dashboard-card',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="dashboard-card" [attr.aria-label]="title || null">
      <header class="dashboard-card__header" *ngIf="title">
        <h2 class="dashboard-card__title">{{ title }}</h2>
      </header>
      <div class="dashboard-card__body">
        <div *ngIf="loading" class="skeleton" aria-busy="true">Chargement...</div>
        <div *ngIf="!loading && error" class="error">
          <p>{{ error }}</p>
          <button type="button" class="retry-btn" (click)="retry.emit()" aria-label="Réessayer">Réessayer</button>
        </div>
        <p *ngIf="!loading && !error && empty" class="empty">{{ emptyMessage }}</p>
        <ng-content *ngIf="!loading && !error && !empty"></ng-content>
      </div>
    </section>
  `,
  styles: [`
    .dashboard-card { border: 1px solid #d9d9d9; border-radius: 8px; padding: 16px; background: #fff; min-height: 140px; overflow-x: auto; }
    .dashboard-card__title { margin: 0 0 12px; font-size: 1rem; }
    .skeleton { min-height: 64px; background: #f2f2f2; border-radius: 4px; padding: 12px; }
    .retry-btn { min-width: 44px; min-height: 44px; padding: 8px 12px; }
    .empty, .error p { margin: 0 0 8px; font-size: 0.95rem; }
  `]
})
export class DashboardCardComponent {
  @Input() title = '';
  @Input() loading = false;
  @Input() error: string | null = null;
  @Input() empty = false;
  @Input() emptyMessage = 'Aucune donnée';
  @Output() retry = new EventEmitter<void>();
}

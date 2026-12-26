import { Component, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardCardComponent } from '../../shared/dashboard-card.component';
import { TimetableCardComponent } from './timetable-card.component';
import { LearnerContextService } from '../../core/learner-context.service';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [CommonModule, DashboardCardComponent, TimetableCardComponent],
  template: `
    <section class="home">
      <div class="home__top">
        <div>
          <p class="home__eyebrow">Tableau de bord</p>
          <h2 class="home__title">Vue d'ensemble</h2>
        </div>
        <div class="view-toggle" role="group" aria-label="Sélection de la vue">
          <button type="button" [class.active]="viewMode==='jour'" (click)="viewMode='jour'" [attr.aria-pressed]="viewMode==='jour'">Jour</button>
          <button type="button" [class.active]="viewMode==='periode'" (click)="viewMode='periode'" [attr.aria-pressed]="viewMode==='periode'">Période</button>
        </div>
      </div>
      <p class="home__context" *ngIf="selectedLearnerId()">Apprenant sélectionné : {{ selectedLearnerId() }}</p>

      <div class="home__grid" aria-label="Cartes du tableau de bord">
        <app-timetable-card [learnerId]="selectedLearnerId()"></app-timetable-card>
        <app-dashboard-card title="Prochains DS" [empty]="true" emptyMessage="Aucun DS prévu"></app-dashboard-card>
        <app-dashboard-card title="Travail à faire" [empty]="true" emptyMessage="Rien à faire, profite"></app-dashboard-card>
        <app-dashboard-card title="Absences et punitions" [empty]="true" emptyMessage="Rien à signaler"></app-dashboard-card>
        <app-dashboard-card title="Dernières notes" [empty]="true" emptyMessage="Pas encore de note"></app-dashboard-card>
        <app-dashboard-card title="Dernières évaluations" [empty]="true" emptyMessage="Pas encore d'évaluation"></app-dashboard-card>
        <app-dashboard-card title="Agenda" [empty]="true" emptyMessage="Aucun événement"></app-dashboard-card>
        <app-dashboard-card title="Informations et sondages" [empty]="true" emptyMessage="Aucune information"></app-dashboard-card>
        <app-dashboard-card title="Discussions" [empty]="true" emptyMessage="Aucun nouveau message"></app-dashboard-card>
        <app-dashboard-card title="Menu de la cantine" [empty]="true" emptyMessage="Menu non publié"></app-dashboard-card>
      </div>
    </section>
  `,
  styles: [`
    .home__top { display:flex; justify-content:space-between; gap:16px; align-items:flex-start; margin-bottom:16px; flex-wrap:wrap; }
    .home__eyebrow { margin:0; color:#555; font-size:0.9rem; }
    .home__title { margin:4px 0 0; font-size:1.4rem; }
    .view-toggle { display:flex; gap:8px; }
    .view-toggle button { min-width:44px; min-height:44px; padding:8px 14px; border:1px solid #999; background:#fff; border-radius:6px; }
    .view-toggle button.active { background:#1f5eff; color:#fff; border-color:#1f5eff; }
    .home__context { margin: 0 0 16px; color:#333; }
    .home__grid { display:grid; gap:16px; grid-template-columns: repeat(4, minmax(0, 1fr)); }
    @media (max-width: 1279px) { .home__grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
    @media (max-width: 1023px) { .home__grid { grid-template-columns: 1fr; } }
  `]
})
export class HomePage {
  private readonly learnerContext = inject(LearnerContextService);
  readonly selectedLearnerId = this.learnerContext.selectedLearnerId;
  viewMode: 'jour' | 'periode' = 'jour';
}

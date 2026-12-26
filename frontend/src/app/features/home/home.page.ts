import { Component, computed, inject, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardCardComponent } from '../../shared/dashboard-card.component';
import { TimetableCardComponent } from './timetable-card.component';
import { LearnerContextService } from '../../core/learner-context.service';
import { RoleService } from '../../core/role.service';
import { RoleConfig } from '../../core/role-config';

const ALL_CARDS = [
  'Emploi du temps',
  'Prochains DS',
  'Travail à faire',
  'Absences et punitions',
  'Dernières notes',
  'Dernières évaluations',
  'Agenda',
  'Informations et sondages',
  'Discussions',
  'Menu de la cantine',
];

const CARD_EMPTY_MESSAGES: Record<string, string> = {
  'Emploi du temps': 'Pas de cours ce jour',
  'Prochains DS': 'Aucun DS prévu',
  'Travail à faire': 'Rien à faire, profite',
  'Absences et punitions': 'Rien à signaler',
  'Dernières notes': 'Pas encore de note',
  'Dernières évaluations': 'Pas encore d\'évaluation',
  'Agenda': 'Aucun événement',
  'Informations et sondages': 'Aucune information',
  'Discussions': 'Aucun nouveau message',
  'Menu de la cantine': 'Menu non publié',
};

interface UserView {
  accountId: string;
  login: string;
  role: string;
  children: { learnerId: string; matricule: string; actif: boolean }[];
}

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
        @for (card of visibleCards(); track card) {
          @if (card === 'Emploi du temps') {
            <app-timetable-card [learnerId]="selectedLearnerId()"></app-timetable-card>
          } @else {
            <app-dashboard-card
              [title]="card"
              [empty]="true"
              [emptyMessage]="emptyMessage(card)"
            ></app-dashboard-card>
          }
        }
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
  private readonly roleService = inject(RoleService);

  readonly emptyMessages = CARD_EMPTY_MESSAGES;

  @Input() user: UserView | null = null;
  readonly selectedLearnerId = this.learnerContext.selectedLearnerId;
  viewMode: 'jour' | 'periode' = 'jour';

  readonly visibleCards = computed(() => {
    const user = this.user;
    if (!user) {
      return [];
    }
    const config = this.roleService.getConfig(user.role);
    return config ? config.cards : [];
  });

  emptyMessage(card: string): string {
    return this.emptyMessages[card] ?? 'Aucune donnée';
  }
}

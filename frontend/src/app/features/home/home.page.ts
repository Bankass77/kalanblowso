import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { DashboardCardComponent } from '../../shared/dashboard-card.component';
import { TimetableCardComponent } from './timetable-card.component';
import { LearnerContextService } from '../../core/learner-context.service';
import { RoleService } from '../../core/role.service';
import { CardConfig } from '../../core/role-config';

const CARD_ROUTE: Record<string, string> = {
  'Absences des élèves': '/absences',
  'Absences et punitions': '/absences',
  'Notes': '/grades',
  'Notes et devoirs': '/grades',
  'Utilisateurs': '/users',
  'Classes et matières': '/classes',
  'Mes classes': '/classes',
  'Absences des enseignants': '/teacher-absences',
  'Discussions': '/discussions',
  'Discussions et cantine': '/discussions',
};

const CARD_EMPTY: Record<string, string> = {
  'Emploi du temps': 'Pas de cours ce jour',
  'Travail à faire': 'Rien à faire, profite',
  'Prochains DS': 'Aucun DS prévu',
  'Notes': 'Pas encore de note',
  'Évaluations': 'Pas encore d\'évaluation',
  'Absences et punitions': 'Rien à signaler',
  'Agenda et informations': 'Rien de prévu',
  'Discussions et cantine': 'Rien de nouveau',
  'Utilisateurs': 'Aucun utilisateur à afficher',
  'Comptes à traiter': 'Aucun compte à traiter',
  'Classes et matières': 'Aucune donnée',
  'Inscriptions': 'Aucun dossier en attente',
  'Emplois du temps': 'Aucun conflit',
  'Absences des élèves': 'Rien à signaler',
  'Absences des enseignants': 'Aucune absence à traiter',
  'Publications': 'Aucune publication',
  'Notes et devoirs': 'Aucune donnée',
  'Discussions': 'Aucun message',
  'Mes cours du jour': 'Pas de cours ce jour',
  'Appel en cours': 'Aucun appel en cours',
  'Devoirs et DS': 'Aucun devoir',
  'Copies à corriger': 'Aucune copie à corriger',
  'Notes à saisir': 'Aucune note à saisir',
  'Compétences': 'Aucune compétence à évaluer',
};

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [CommonModule, RouterLink, DashboardCardComponent, TimetableCardComponent],
  template: `
    <div class="dashboard">
      <section class="dashboard__header">
        <div>
          <h2 class="dashboard__title">{{ roleTitle() }}</h2>
          <p class="dashboard__subtitle">Vue d'ensemble selon votre profil.</p>
        </div>
        <div class="view-toggle" *ngIf="showViewToggle()" aria-label="Mode d'affichage">
          <button type="button" [class.active]="viewMode()==='day'" (click)="viewMode.set('day')">Jour</button>
          <button type="button" [class.active]="viewMode()==='period'" (click)="viewMode.set('period')">Période</button>
        </div>
      </section>
      <div class="cards">
        <ng-container *ngFor="let card of visibleCards()">
          <app-timetable-card
            *ngIf="card.title === 'Emploi du temps' || card.title === 'Mes cours du jour'; else genericCard"
            [learnerId]="selectedLearnerId()">
          </app-timetable-card>
          <ng-template #genericCard>
            <app-dashboard-card [title]="card.title">
              <p class="card-desc">{{ card.description }}</p>
              <p class="empty">{{ emptyFor(card.title) }}</p>
              <p class="action">
                <a *ngIf="routeFor(card.title) as r" [routerLink]="r">{{ card.action }}</a>
                <span *ngIf="!routeFor(card.title)">{{ card.action }}</span>
              </p>
            </app-dashboard-card>
          </ng-template>
        </ng-container>
      </div>
    </div>
  `,
  styles: [`
    .dashboard { display: grid; gap: 20px; }
    .dashboard__header { background: #fff; border: 1px solid #e5e7eb; border-radius: 10px; padding: 18px; display:flex; justify-content:space-between; gap:16px; align-items:flex-start; flex-wrap:wrap; }
    .dashboard__title { margin: 0; color: #1f5eff; font-size: 28px; }
    .dashboard__subtitle { margin: 6px 0 0; color: #555; }
    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 16px; }
    .card-desc { margin: 0; color: #444; font-size: 14px; }
    .empty { margin: 0; color: #666; font-size: 14px; }
    .action { margin: 0; color: #1f5eff; font-size: 14px; font-weight: 600; }
    .action a { color: #1f5eff; text-decoration: none; }
    .view-toggle { display:flex; gap:8px; }
    .view-toggle button { min-height:40px; padding:8px 14px; border:1px solid #cfd7e3; background:#fff; border-radius:8px; cursor:pointer; }
    .view-toggle button.active { background:#1f5eff; color:#fff; border-color:#1f5eff; }
  `]
})
export class HomePage implements OnInit {
  private readonly learnerContext = inject(LearnerContextService);
  private readonly roleService = inject(RoleService);
  private readonly http = inject(HttpClient);
  readonly summary = signal<any>(null);
  readonly viewMode = signal<'day' | 'period'>('day');

  selectedLearnerId = this.learnerContext.selectedLearnerId;

  roleTitle = computed(() => this.roleService.getConfig(this.roleService.currentRole)?.title ?? 'Accueil');
  visibleCards = computed<CardConfig[]>(() => this.roleService.getConfig(this.roleService.currentRole)?.cards ?? []);
  showViewToggle = computed(() => {
    const r = this.roleService.currentRole;
    return r === 'ELEVE' || r === 'PARENT';
  });

  ngOnInit(): void {
    const role = this.roleService.currentRole;
    if (role === 'ADMIN' || role === 'VIE_SCOLAIRE') {
      this.http.get<any>('/api/attendance/summary').subscribe({ next: v => this.summary.set({ ...(this.summary() ?? {}), ...v }), error: () => {} });
    }
    if (role === 'ADMIN') {
      this.http.get<any[]>('/api/1/users').subscribe({ next: users => this.summary.set({ ...(this.summary() ?? {}), users: users.length }), error: () => {} });
    }
    const learnerId = this.selectedLearnerId();
    if ((role === 'ELEVE' || role === 'PARENT') && learnerId && learnerId !== 'null' && learnerId !== 'undefined') {
      this.http.get<any>('/bff/home/summary', { params: { learnerId } }).subscribe({
        next: v => this.summary.set({ ...(this.summary() ?? {}), ...v }),
        error: () => {}
      });
    }
  }

  emptyFor(title: string): string {
    const s = this.summary();
    if (s) {
      if (title === 'Utilisateurs') return `${s.users ?? 0} utilisateur(s)`;
      if (title === 'Absences des élèves') return `${s.studentAbsences ?? 0} absence(s) déclarée(s)`;
      if (title === 'Absences des enseignants') return `${s.teacherAbsences ?? 0} absence(s), ${s.teacherAbsencesPending ?? 0} à valider`;
      if (title === 'Absences et punitions' && s.absencesCount !== undefined) return `${s.absencesCount} absence(s)`;
    }
    return CARD_EMPTY[title] ?? 'Aucune donnée.';
  }

  routeFor(title: string): string | null {
    return CARD_ROUTE[title] ?? null;
  }
}

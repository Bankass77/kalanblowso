import { Component, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TimetableCardComponent } from './timetable-card.component';
import { LearnerContextService } from '../../core/learner-context.service';
import { RoleService } from '../../core/role.service';

@Component({
  selector: 'app-timetable-page',
  standalone: true,
  imports: [CommonModule, TimetableCardComponent],
  template: `
    <div class="page">
      <div class="page__header">
        <h2 *ngIf="isAdmin()">Emploi du temps</h2>
        <p class="muted" *ngIf="isLearner()">Consultez votre emploi du temps par jour.</p>
      </div>

      <div class="card" *ngIf="isAdmin()">
        <p class="empty">La gestion par classe n'est pas encore disponible.</p>
      </div>

      <ng-container *ngIf="!isAdmin()">
        <p class="muted" *ngIf="!isLearner()">Consultez l'emploi du temps de l'élève sélectionné.</p>
        <app-timetable-card [learnerId]="selectedLearnerId()" noLearnerMessage="Aucun élève sélectionné."></app-timetable-card>
      </ng-container>
    </div>
  `,
  styles: [`
    :host { display: block; min-width: 0; }
    .page { min-width: 0; }
  `]
})
export class TimetablePage {
  private readonly learnerContext = inject(LearnerContextService);
  private readonly roleService = inject(RoleService);
  selectedLearnerId = computed(() => this.learnerContext.selectedLearnerId());
  isLearner = computed(() => {
    const r = this.roleService.currentRole;
    return r === 'ELEVE' || r === 'PARENT';
  });
  isAdmin = computed(() => this.roleService.currentRole === 'ADMIN');
}

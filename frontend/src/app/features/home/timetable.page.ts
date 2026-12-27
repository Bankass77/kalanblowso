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
        <h2>Emploi du temps</h2>
        <p class="muted" *ngIf="isLearner()">Consultez votre emploi du temps par jour.</p>
        <p class="muted" *ngIf="!isLearner()">Consultez l'emploi du temps de l'élève sélectionné.</p>
      </div>

      <app-timetable-card [learnerId]="selectedLearnerId()"></app-timetable-card>
    </div>
  `
})
export class TimetablePage {
  private readonly learnerContext = inject(LearnerContextService);
  private readonly roleService = inject(RoleService);
  selectedLearnerId = computed(() => this.learnerContext.selectedLearnerId());
  isLearner = computed(() => {
    const r = this.roleService.currentRole;
    return r === 'ELEVE' || r === 'PARENT';
  });
}

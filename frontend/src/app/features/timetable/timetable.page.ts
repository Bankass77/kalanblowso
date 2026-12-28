import { Component, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TimetableCardComponent } from './timetable-card.component';
import { LearnerContextService } from '../../core/learner-context.service';
import { RoleService } from '../../core/role.service';

@Component({
  selector: 'app-timetable-page',
  standalone: true,
  imports: [CommonModule, TimetableCardComponent],
  templateUrl: './timetable.page.html',
  styleUrl: './timetable.page.scss'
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

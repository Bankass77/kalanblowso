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
      <h2>Emploi du temps</h2>
      <p class="muted" *ngIf="isLearner()">Consultez votre emploi du temps par jour.</p>
      <p class="muted" *ngIf="!isLearner()">Vue de démonstration de l'emploi du temps.</p>
      <app-timetable-card [learnerId]="selectedLearnerId()"></app-timetable-card>
      <div class="card" *ngIf="!isLearner()">
        <h3>Créneaux (démo)</h3>
        <table class="table">
          <thead><tr><th>Classe</th><th>Jour</th><th>Heure</th><th>Matière</th><th>Salle</th></tr></thead>
          <tbody>
            <tr><td>3A</td><td>Lundi</td><td>08:00 - 10:00</td><td>Mathématiques</td><td>S1</td></tr>
            <tr><td>3A</td><td>Lundi</td><td>10:15 - 12:15</td><td>Français</td><td>S2</td></tr>
            <tr><td>3B</td><td>Mardi</td><td>08:00 - 10:00</td><td>Anglais</td><td>S3</td></tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} h2,h3{margin:0;color:#1f5eff} .muted{margin:0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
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
}

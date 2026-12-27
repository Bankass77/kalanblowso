import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AbsenceService, AbsenceView } from './absence.service';
import { RoleService } from '../../core/role.service';
import { LearnerContextService } from '../../core/learner-context.service';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-absence-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Absences et punitions</h2>
      </div>

      <p class="feedback feedback--success" *ngIf="successMessage">{{ successMessage }}</p>
      <p class="feedback feedback--error" *ngIf="errorMessage">{{ errorMessage }}</p>

      <form class="card form" [formGroup]="form" (ngSubmit)="create()" *ngIf="canCreate">
        <h3>Déclarer une absence</h3>
        <div class="grid">
          <label>Apprenant (ID)
            <input formControlName="learnerId" type="text" />
          </label>
          <label>Inscription (ID)
            <input formControlName="enrollmentId" type="text" />
          </label>
          <label>Statut
            <select formControlName="status">
              <option value="ABSENT">ABSENT</option>
              <option value="RETARD">RETARD</option>
              <option value="JUSTIFIE">JUSTIFIÉ</option>
            </select>
          </label>
          <label>Date
            <input formControlName="date" type="date" />
          </label>
        </div>
        <div class="actions">
          <button type="submit" [disabled]="form.invalid">Enregistrer</button>
        </div>
      </form>

      <div class="card">
        <table class="table">
          <thead>
            <tr><th>Date</th><th>Inscription</th><th>Statut</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let a of absences">
              <td>{{ a.date }}</td>
              <td>{{ a.enrollmentId }}</td>
              <td>{{ a.status }}</td>
            </tr>
            <tr *ngIf="absences.length === 0">
              <td colspan="3" class="empty">Aucune absence.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .page { display: grid; gap: 16px; }
    .page__header h2 { margin: 0; color: #1f5eff; }
    .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 10px; padding: 16px; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 12px; }
    label { display: grid; gap: 6px; font-size: 14px; font-weight: 600; }
    input, select { padding: 10px; border: 1px solid #cfd7e3; border-radius: 8px; font-size: 14px; }
    .actions { display: flex; gap: 8px; margin-top: 12px; }
    button { min-height: 40px; padding: 8px 14px; border: none; border-radius: 8px; background: #1f5eff; color: #fff; cursor: pointer; }
    .table { width: 100%; border-collapse: collapse; }
    th, td { padding: 10px 8px; border-bottom: 1px solid #eef0f3; text-align: left; }
    .empty { color: #666; }
    .feedback { margin: 0; padding: 10px 12px; border-radius: 8px; }
    .feedback--success { background: #e8f5e9; color: #1e7a3a; }
    .feedback--error { background: #fdecea; color: #b42318; }
  `]
})
export class AbsenceListComponent implements OnInit {
  private readonly absenceService = inject(AbsenceService);
  private readonly roleService = inject(RoleService);
  private readonly learnerContext = inject(LearnerContextService);
  private readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  absences: AbsenceView[] = [];
  successMessage = '';
  errorMessage = '';

  form = this.fb.group({
    learnerId: ['', Validators.required],
    enrollmentId: ['', Validators.required],
    status: ['ABSENT', Validators.required],
    date: ['', Validators.required],
  });

  get canCreate(): boolean {
    return this.roleService.hasPermission(this.roleService.currentRole, 'absences:create');
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    const role = this.roleService.currentRole;
    if (role === 'ELEVE' || role === 'PARENT') {
      const learnerId = this.learnerContext.selectedLearnerId();
      if (learnerId) {
        this.loadForLearner(learnerId);
        return;
      }
      // contexte pas encore prêt (me() async) : on le recharge
      this.auth.me().subscribe({
        next: user => {
          const id = this.learnerContext.selectedLearnerId() ?? user.children?.[0]?.learnerId ?? null;
          if (!id) { this.errorMessage = "Aucun élève sélectionné."; return; }
          this.learnerContext.select(id);
          this.loadForLearner(id);
        },
        error: () => this.errorMessage = "Aucun élève sélectionné."
      });
      return;
    }

    this.absenceService.getAbsences().subscribe({
      next: absences => this.absences = absences,
      error: () => this.errorMessage = 'Impossible de charger les absences.'
    });
  }

  private loadForLearner(learnerId: string): void {
    this.errorMessage = '';
    this.absenceService.getAbsencesForLearner(learnerId).subscribe({
      next: absences => this.absences = absences,
      error: () => this.errorMessage = 'Impossible de charger les absences.'
    });
  }

  create(): void {
    this.successMessage = '';
    this.errorMessage = '';
    if (this.form.invalid) return;
    const value = this.form.getRawValue();
    this.absenceService.createAbsence({
      enrollmentId: value.enrollmentId!,
      learnerId: value.learnerId!,
      status: value.status!,
      date: value.date!,
    }).subscribe({
      next: () => {
        this.successMessage = 'Absence enregistrée.';
        this.form.reset({ learnerId: '', enrollmentId: '', status: 'ABSENT', date: '' });
        this.load();
      },
      error: () => this.errorMessage = "L'enregistrement a échoué."
    });
  }
}

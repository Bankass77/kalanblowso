import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RoleService } from '../../core/role.service';

interface GradeRow { eleve: string; matiere: string; evaluation: string; note: string; }

@Component({
  selector: 'app-grade-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="page">
      <h2>Notes et évaluations</h2>
      <p class="muted">Consultez et saisissez les notes selon votre profil.</p>

      <form class="card" [formGroup]="form" (ngSubmit)="save()" *ngIf="canManage">
        <h3>Saisir une note</h3>
        <div class="grid">
          <label>Élève <input formControlName="eleve" placeholder="Nom Prénom" /></label>
          <label>Matière <input formControlName="matiere" placeholder="Mathématiques" /></label>
          <label>Évaluation <input formControlName="evaluation" placeholder="Contrôle 1" /></label>
          <label>Note /20 <input formControlName="note" placeholder="15/20" /></label>
        </div>
        <div class="actions"><button type="submit" [disabled]="form.invalid">Enregistrer</button></div>
        <p class="error" *ngIf="formError">{{ formError }}</p>
        <p class="ok" *ngIf="message">{{message}}</p>
      </form>

      <div class="card">
        <table class="table">
          <thead><tr><th>Élève</th><th>Matière</th><th>Évaluation</th><th>Note</th></tr></thead>
          <tbody>
            <tr *ngFor="let g of rows"><td>{{g.eleve}}</td><td>{{g.matiere}}</td><td>{{g.evaluation}}</td><td>{{g.note}}</td></tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} h2,h3{margin:0;color:#1f5eff} .muted{margin:0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;display:grid;gap:12px}
    .grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:12px}
    label{display:grid;gap:6px;font-size:14px;font-weight:600}
    input{padding:10px;border:1px solid #cfd7e3;border-radius:8px}
    button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;width:fit-content}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left}
    .ok{margin:0;color:#1e7a3a} .error{margin:0;color:#b42318}
  `]
})
export class GradeListComponent {
  private readonly roleService = inject(RoleService);
  private readonly fb = inject(FormBuilder);
  message = '';
  formError = '';
  rows: GradeRow[] = [
    { eleve: 'Fanny PARENT', matiere: 'Mathématiques', evaluation: 'Contrôle 1', note: '15/20' },
    { eleve: 'Fanny PARENT', matiere: 'Français', evaluation: 'Dictée', note: '12/20' },
    { eleve: 'Fanny PARENT', matiere: 'Anglais', evaluation: 'Test oral', note: '14/20' },
  ];
  form = this.fb.group({
    eleve: ['', Validators.required],
    matiere: ['', Validators.required],
    evaluation: ['', Validators.required],
    note: ['', Validators.required],
  });

  get canManage() { return this.roleService.hasPermission(this.roleService.currentRole, 'grades:create'); }

  save() {
    this.message = ''; this.formError = '';
    if (this.form.invalid) { this.formError = 'Tous les champs sont obligatoires.'; return; }
    const v = this.form.getRawValue();
    const note = (v.note || '').trim();
    if (!/^(20|1?\d)([.,]\d{1,2})?\s*(\/\s*20)?$/.test(note)) {
      this.formError = 'Note invalide. Exemple : 15/20';
      return;
    }
    this.rows = [{ eleve: v.eleve!.trim(), matiere: v.matiere!.trim(), evaluation: v.evaluation!.trim(), note }, ...this.rows];
    this.message = 'Note enregistrée (démo).';
    this.form.reset();
  }
}

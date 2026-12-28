import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { TeacherAbsenceService, TeacherAbsenceView } from './teacher-absence.service';
import { RoleService } from '../../core/role.service';

@Component({
  selector: 'app-teacher-absence-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="page">
      <h2>Absences des enseignants</h2>
      <p class="feedback success" *ngIf="success">{{success}}</p>
      <p class="feedback error" *ngIf="error">{{error}}</p>

      <form class="card" [formGroup]="form" (ngSubmit)="declare()" *ngIf="canDeclare">
        <h3>Déclarer une absence</h3>
        <div class="grid">
          <label>Enseignant <input formControlName="teacherId" placeholder="Identifiant de l'enseignant" /></label>
          <label>Début <input type="date" formControlName="startDate" /></label>
          <label>Fin <input type="date" formControlName="endDate" /></label>
          <label>Motif <input formControlName="reason" /></label>
        </div>
        <button type="submit" [disabled]="form.invalid">Déclarer</button>
      </form>

      <div class="card">
        <table class="table">
          <thead><tr><th>Enseignant</th><th>Début</th><th>Fin</th><th>Motif</th><th>Statut</th><th *ngIf="isAdmin">Actions</th></tr></thead>
          <tbody>
            <tr *ngFor="let a of items">
              <td>{{shortId(a.teacherId)}}</td><td>{{a.startDate}}</td><td>{{a.endDate}}</td><td>{{a.reason || '—'}}</td><td>{{a.status}}</td>
              <td *ngIf="isAdmin" class="actions">
                <button type="button" class="secondary" (click)="setStatus(a,'VALIDEE')">Valider</button>
                <button type="button" class="danger" (click)="remove(a)">Supprimer</button>
              </td>
            </tr>
            <tr *ngIf="items.length===0"><td [attr.colspan]="isAdmin ? 6 : 5" class="empty">Aucune absence.</td></tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} h2{margin:0;color:#1f5eff} .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px}
    .grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:12px} label{display:grid;gap:6px;font-size:14px;font-weight:600}
    input{padding:10px;border:1px solid #cfd7e3;border-radius:8px} button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;margin-top:12px}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left}
    .actions{display:flex;gap:8px} .secondary{background:#eef2f7;color:#1a1a1a} .danger{background:#d93025}
    .feedback{margin:0;padding:10px 12px;border-radius:8px}.success{background:#e8f5e9;color:#1e7a3a}.error{background:#fdecea;color:#b42318}.empty{color:#666}
  `]
})
export class TeacherAbsenceListComponent implements OnInit {
  private readonly service = inject(TeacherAbsenceService);
  private readonly roleService = inject(RoleService);
  private readonly fb = inject(FormBuilder);
  items: TeacherAbsenceView[] = [];
  success = ''; error = '';
  form = this.fb.group({ teacherId: ['', Validators.required], startDate: ['', Validators.required], endDate: ['', Validators.required], reason: [''] });

  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }
  get canDeclare() { return this.isAdmin || this.roleService.currentRole === 'ENSEIGNANT'; }

  ngOnInit() { this.load(); }
  load() { if (!this.isAdmin) { this.items = []; return; } this.service.listAll().subscribe({ next: v => this.items = v, error: () => this.error = 'Chargement impossible.' }); }
  declare() {
    if (this.form.invalid) return;
    const v = this.form.getRawValue();
    this.service.declare({ teacherId: v.teacherId!, startDate: v.startDate!, endDate: v.endDate!, reason: v.reason || '' }).subscribe({
      next: () => { this.success = 'Absence déclarée.'; this.error=''; this.form.reset(); this.load(); },
      error: () => { this.error = 'Échec de la déclaration.'; this.success=''; }
    });
  }
  setStatus(a: TeacherAbsenceView, status: string) { this.service.updateStatus(a.id, status).subscribe({ next: () => this.load(), error: () => this.error = 'Échec.' }); }
  remove(a: TeacherAbsenceView) { if (!confirm('Supprimer cette absence ?')) return; this.service.remove(a.id).subscribe({ next: () => this.load(), error: () => this.error = 'Suppression impossible.' }); }
  shortId(value: string | null | undefined): string { if (!value) return ''; return value.length > 8 ? `${value.slice(0, 8)}…` : value; }
}

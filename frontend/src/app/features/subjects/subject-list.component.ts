import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { SubjectService, SubjectView, CoefficientView } from './subject.service';
import { RoleService } from '../../core/role.service';

@Component({
  selector: 'app-subject-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Matières et coefficients</h2>
        <p class="muted">Gestion des matières par établissement et coefficients par niveau de programme.</p>
      </div>

      <p class="feedback feedback--success" *ngIf="successMessage">{{ successMessage }}</p>
      <p class="feedback feedback--error" *ngIf="errorMessage">{{ errorMessage }}</p>

      <div class="card filters">
        <label>Établissement (ID) <input [(ngModel)]="etablissementId" placeholder="UUID établissement" /></label>
        <div class="actions"><button type="button" (click)="loadSubjects()">Charger les matières</button></div>
      </div>

      <div class="card" *ngIf="isAdmin">
        <h3>Matières</h3>
        <form class="card form" (ngSubmit)="saveSubject()">
          <h4>{{ editingSubjectId ? 'Modifier la matière' : 'Créer une matière' }}</h4>
          <div class="grid">
            <label>Code <input [(ngModel)]="subjectForm.code" name="scode" required /></label>
            <label>Libellé <input [(ngModel)]="subjectForm.libelle" name="slibelle" required /></label>
            <label class="check"><input type="checkbox" [(ngModel)]="subjectForm.obligatoire" name="sobligatoire" /> Obligatoire</label>
            <label class="check"><input type="checkbox" [(ngModel)]="subjectForm.actif" name="sactif" /> Actif</label>
          </div>
          <div class="actions">
            <button type="submit">{{ editingSubjectId ? 'Enregistrer' : 'Créer' }}</button>
            <button type="button" class="secondary" *ngIf="editingSubjectId" (click)="cancelSubjectEdit()">Annuler</button>
          </div>
        </form>

        <table class="table" *ngIf="subjects.length > 0">
          <thead><tr><th>Code</th><th>Libellé</th><th>Obligatoire</th><th>Actif</th><th>Actions</th></tr></thead>
          <tbody>
            <tr *ngFor="let s of subjects">
              <td>{{ s.code }}</td><td>{{ s.libelle }}</td><td>{{ s.obligatoire ? 'Oui' : 'Non' }}</td>
              <td>{{ s.actif ? 'Oui' : 'Non' }}</td>
              <td class="row-actions">
                <button type="button" class="secondary" (click)="startEditSubject(s)">Modifier</button>
                <button type="button" class="danger" (click)="deleteSubject(s)">Supprimer</button>
              </td>
            </tr>
          </tbody>
        </table>
        <p class="empty" *ngIf="subjectsLoaded && subjects.length === 0">Aucune matière pour cet établissement.</p>
      </div>

      <div class="card" *ngIf="!isAdmin">
        <h3>Matières (lecture)</h3>
        <table class="table" *ngIf="subjects.length > 0">
          <thead><tr><th>Code</th><th>Libellé</th><th>Obligatoire</th><th>Actif</th></tr></thead>
          <tbody>
            <tr *ngFor="let s of subjects">
              <td>{{ s.code }}</td><td>{{ s.libelle }}</td><td>{{ s.obligatoire ? 'Oui' : 'Non' }}</td><td>{{ s.actif ? 'Oui' : 'Non' }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card coefficients">
        <h3>Coefficients par programme et niveau</h3>
        <label>Programme
          <select [(ngModel)]="selectedProgramId" (change)="loadLevelsForProgram()">
            <option value="">Sélectionner un programme</option>
            <option *ngFor="let p of programs" [value]="p.id">{{ p.code }} - {{ p.nom }}</option>
          </select>
        </label>
        <label>Niveau
          <select [(ngModel)]="selectedLevelId" (change)="loadCoefficients()">
            <option value="">Sélectionner un niveau</option>
            <option *ngFor="let l of levels" [value]="l.id">{{ l.libelle }} (ordre {{ l.ordre }})</option>
          </select>
        </label>

        <table class="table" *ngIf="coefficients.length > 0 && selectedLevelId">
          <thead><tr><th>Matière</th><th>Coefficient</th><th>Action</th></tr></thead>
          <tbody>
            <tr *ngFor="let c of coefficients">
              <td>{{ getSubjectLibelle(c.subjectId) }}</td>
              <td><input type="number" step="0.01" min="0" [(ngModel)]="c.coefficient" name="coef_{{c.subjectId}}" /></td>
              <td class="row-actions">
                <button type="button" class="secondary" (click)="saveCoefficient(c)">Enregistrer</button>
                <button type="button" class="danger" *ngIf="isAdmin" (click)="deleteCoefficient(c)">Supprimer</button>
              </td>
            </tr>
          </tbody>
        </table>
        <p class="empty" *ngIf="selectedLevelId && coefficientsLoaded && coefficients.length === 0">Aucun coefficient pour ce niveau.</p>

        <div class="actions" *ngIf="isAdmin && selectedLevelId && !addingCoefficient">
          <button type="button" (click)="addingCoefficient = true">Ajouter une matière</button>
        </div>
        <form class="card form" *ngIf="addingCoefficient && selectedLevelId" (ngSubmit)="createCoefficient()">
          <h4>Ajouter un coefficient</h4>
          <div class="grid">
            <label>Matière
              <select [(ngModel)]="newCoefficientSubjectId" name="ncs" required>
                <option value="">Sélectionner une matière</option>
                <option *ngFor="let s of subjects" [value]="s.id">{{ s.code }} - {{ s.libelle }}</option>
              </select>
            </label>
            <label>Coefficient <input type="number" step="0.01" min="0" [(ngModel)]="newCoefficientValue" name="ncv" required /></label>
          </div>
          <div class="actions">
            <button type="submit">Ajouter</button>
            <button type="button" class="secondary" (click)="addingCoefficient = false">Annuler</button>
          </div>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} h2,h3,h4{margin:0;color:#1f5eff} .muted{margin:0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;display:grid;gap:12px}
    .filters{grid-template-columns:repeat(auto-fit,minmax(180px,1fr))}
    label{display:grid;gap:6px;font-size:14px;font-weight:600}
    input,select{padding:10px;border:1px solid #cfd7e3;border-radius:8px;min-height:40px}
    .grid{display:grid;gap:12px;grid-template-columns:repeat(auto-fit,minmax(160px,1fr))}
    .check{align-items:center;grid-template-columns:auto 1fr}
    .actions,.row-actions{display:flex;gap:8px;align-items:end;flex-wrap:wrap}
    button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;width:fit-content}
    button.secondary{background:#eef2f7;color:#1a1a1a}
    button.danger{background:#b42318}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
    .empty{margin:0;color:#666}
    .feedback{margin:0;padding:10px 12px;border-radius:8px}
    .feedback--success{background:#e8f5e9;color:#1e7a3a}
    .feedback--error{background:#fdecea;color:#b42318}
  `]
})
export class SubjectListComponent {
  private readonly subjectService = inject(SubjectService);
  private readonly http = inject(HttpClient);
  private readonly roleService = inject(RoleService);

  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }

  etablissementId = '';
  subjects: SubjectView[] = [];
  subjectsLoaded = false;
  subjectForm = { code: '', libelle: '', obligatoire: true, actif: true };
  editingSubjectId: string | null = null;
  successMessage = ''; errorMessage = '';

  // Programmes / niveaux / coefficients
  programs: any[] = [];
  levels: any[] = [];
  selectedProgramId = '';
  selectedLevelId = '';
  coefficients: CoefficientView[] = [];
  coefficientsLoaded = false;
  addingCoefficient = false;
  newCoefficientSubjectId = '';
  newCoefficientValue = 0;

  get subjectLibelles() { return new Map(this.subjects.map(s => [s.id, s])); }

  getSubjectLibelle(subjectId: string) {
    const s = this.subjectLibelles.get(subjectId);
    return s ? `${s.code} - ${s.libelle}` : subjectId;
  }

  loadSubjects() {
    this.successMessage = ''; this.errorMessage = '';
    if (!this.etablissementId) return;
    this.subjectsLoaded = false;
    this.subjectService.getSubjects(this.etablissementId).subscribe({
      next: r => { this.subjects = r; this.subjectsLoaded = true; this.loadPrograms(); },
      error: () => { this.errorMessage = 'Impossible de charger les matières.'; this.subjectsLoaded = true; }
    });
  }

  loadPrograms() {
    if (!this.etablissementId) { this.programs = []; return; }
    this.http.get<any[]>(`/api/programs?etablissementId=${encodeURIComponent(this.etablissementId)}`)
      .subscribe({ next: r => this.programs = r, error: () => this.programs = [] });
  }

  loadLevelsForProgram() {
    this.levels = []; this.selectedLevelId = ''; this.coefficients = [];
    if (!this.selectedProgramId) return;
    this.http.get<any[]>(`/api/programs/${this.selectedProgramId}/levels`)
      .subscribe({ next: r => this.levels = r, error: () => this.levels = [] });
  }

  loadCoefficients() {
    this.coefficients = []; this.coefficientsLoaded = false;
    if (!this.selectedProgramId || !this.selectedLevelId) return;
    this.subjectService.getCoefficients(this.selectedProgramId, this.selectedLevelId)
      .subscribe({ next: r => { this.coefficients = r; this.coefficientsLoaded = true; },
        error: () => { this.coefficients = []; this.coefficientsLoaded = true; } });
  }

  saveSubject() {
    this.successMessage = ''; this.errorMessage = '';
    const body = {
      etablissementId: this.etablissementId,
      code: this.subjectForm.code,
      libelle: this.subjectForm.libelle,
      obligatoire: this.subjectForm.obligatoire,
      actif: this.subjectForm.actif
    };
    const obs = this.editingSubjectId
      ? this.subjectService.updateSubject(this.editingSubjectId, body)
      : this.subjectService.createSubject(body);
    obs.subscribe({
      next: () => { this.successMessage = 'Matière enregistrée.'; this.cancelSubjectEdit(); this.loadSubjects(); },
      error: (e) => this.errorMessage = e?.error?.detail || e?.error?.message || 'Échec.'
    });
  }

  deleteSubject(s: SubjectView) {
    this.errorMessage = '';
    this.subjectService.deleteSubject(s.id).subscribe({
      next: () => { this.successMessage = 'Matière supprimée.'; this.loadSubjects(); },
      error: (e) => this.errorMessage = e?.error?.detail || e?.error?.message || 'Suppression impossible (matière utilisée ?)'
    });
  }

  startEditSubject(s: SubjectView) {
    this.editingSubjectId = s.id;
    this.subjectForm = { code: s.code, libelle: s.libelle, obligatoire: s.obligatoire, actif: s.actif };
  }
  cancelSubjectEdit() { this.editingSubjectId = null; this.subjectForm = { code: '', libelle: '', obligatoire: true, actif: true }; }

  saveCoefficient(c: CoefficientView) {
    this.errorMessage = '';
    this.subjectService.createCoefficient(this.selectedProgramId, this.selectedLevelId, {
      matiereId: c.subjectId,
      coefficient: c.coefficient
    }).subscribe({
      next: () => { this.successMessage = 'Coefficient enregistré.'; this.loadCoefficients(); },
      error: (e) => this.errorMessage = e?.error?.detail || e?.error?.message || 'Échec.'
    });
  }

  deleteCoefficient(c: CoefficientView) {
    this.errorMessage = '';
    this.subjectService.deleteCoefficient(this.selectedProgramId, this.selectedLevelId, c.subjectId)
      .subscribe({
        next: () => { this.successMessage = 'Coefficient supprimé.'; this.loadCoefficients(); },
        error: (e) => this.errorMessage = e?.error?.detail || e?.error?.message || 'Échec.'
      });
  }

  createCoefficient() {
    this.errorMessage = '';
    this.subjectService.createCoefficient(this.selectedProgramId, this.selectedLevelId, {
      matiereId: this.newCoefficientSubjectId,
      coefficient: this.newCoefficientValue
    }).subscribe({
      next: () => { this.successMessage = 'Coefficient ajouté.'; this.addingCoefficient = false; this.newCoefficientSubjectId = ''; this.newCoefficientValue = 0; this.loadCoefficients(); },
      error: (e) => this.errorMessage = e?.error?.detail || e?.error?.message || 'Échec.'
    });
  }
}

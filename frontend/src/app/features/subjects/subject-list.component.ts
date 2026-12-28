import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { CheckboxModule } from 'primeng/checkbox';
import { TagModule } from 'primeng/tag';
import { SelectModule } from 'primeng/select';
import { SubjectService, SubjectView, CoefficientView } from './subject.service';
import { RoleService } from '../../core/role.service';
import { EstablishmentService, EstablishmentView } from '../../core/establishment.service';

@Component({
  selector: 'app-subject-list',
  standalone: true,
  imports: [CommonModule, FormsModule, TableModule, ButtonModule, InputTextModule, CheckboxModule, TagModule, SelectModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Matières et coefficients</h2>
        <p class="muted">Gestion des matières par établissement et coefficients par niveau de programme.</p>
      </div>

      <p class="feedback feedback--success" *ngIf="successMessage">{{ successMessage }}</p>
      <p class="feedback feedback--error" *ngIf="errorMessage">{{ errorMessage }}</p>

      <div class="card">
        <div class="row">
          <label style="min-width:320px">Établissement
            <p-select [options]="establishmentOptions" [(ngModel)]="etablissementId" optionLabel="label" optionValue="id"
              placeholder="Sélectionner un établissement" (onChange)="loadSubjects()" [style]="{'width':'100%'}" />
          </label>
          <div class="actions"><p-button label="Charger les matières" icon="pi pi-search" (onClick)="loadSubjects()" size="small" /></div>
        </div>
        <p class="empty" *ngIf="establishments.length === 0 && establishmentsLoaded">Aucun établissement disponible.</p>
      </div>

      <div class="card" *ngIf="isAdmin">
        <h3>{{ editingSubjectId ? 'Modifier la matière' : 'Créer une matière' }}</h3>
        <form class="grid" (ngSubmit)="saveSubject()">
          <label>Code <input pInputText [(ngModel)]="subjectForm.code" name="scode" required /></label>
          <label>Libellé <input pInputText [(ngModel)]="subjectForm.libelle" name="slibelle" required /></label>
          <label class="check" style="padding-top:22px"><p-checkbox [(ngModel)]="subjectForm.obligatoire" name="sobligatoire" [binary]="true" inputId="soblig" /> <span>Obligatoire</span></label>
          <label class="check" style="padding-top:22px"><p-checkbox [(ngModel)]="subjectForm.actif" name="sactif" [binary]="true" inputId="sactif" /> <span>Actif</span></label>
        </form>
        <div class="actions">
          <p-button [label]="editingSubjectId ? 'Enregistrer' : 'Créer'" icon="pi pi-check" (onClick)="saveSubject()" size="small" />
          <p-button label="Annuler" severity="secondary" size="small" *ngIf="editingSubjectId" (onClick)="cancelSubjectEdit()" />
        </div>

        <p-table [value]="subjects" *ngIf="subjects.length > 0" size="small" [rowHover]="true">
          <ng-template pTemplate="header">
            <tr><th>Code</th><th>Libellé</th><th>Obligatoire</th><th>Statut</th><th style="width:14rem">Actions</th></tr>
          </ng-template>
          <ng-template pTemplate="body" let-s>
            <tr>
              <td>{{ s.code }}</td>
              <td>{{ s.libelle }}</td>
              <td>{{ s.obligatoire ? 'Oui' : 'Non' }}</td>
              <td><p-tag [value]="s.actif ? 'Actif' : 'Inactif'" [severity]="s.actif ? 'success' : 'secondary'" /></td>
              <td class="row-actions">
                <p-button label="Modifier" icon="pi pi-pencil" severity="secondary" size="small" [text]="true" (onClick)="startEditSubject(s)" />
                <p-button label="Supprimer" icon="pi pi-trash" severity="danger" size="small" [text]="true" (onClick)="deleteSubject(s)" />
              </td>
            </tr>
          </ng-template>
        </p-table>
        <p class="empty" *ngIf="subjectsLoaded && subjects.length === 0">Aucune matière pour cet établissement.</p>
      </div>

      <div class="card" *ngIf="!isAdmin">
        <h3>Matières (lecture)</h3>
        <p-table [value]="subjects" *ngIf="subjects.length > 0" size="small">
          <ng-template pTemplate="header">
            <tr><th>Code</th><th>Libellé</th><th>Obligatoire</th><th>Statut</th></tr>
          </ng-template>
          <ng-template pTemplate="body" let-s>
            <tr>
              <td>{{ s.code }}</td><td>{{ s.libelle }}</td><td>{{ s.obligatoire ? 'Oui' : 'Non' }}</td>
              <td><p-tag [value]="s.actif ? 'Actif' : 'Inactif'" [severity]="s.actif ? 'success' : 'secondary'" /></td>
            </tr>
          </ng-template>
        </p-table>
        <p class="empty" *ngIf="subjectsLoaded && subjects.length === 0">Aucune matière pour cet établissement.</p>
      </div>

      <div class="card">
        <h3>Coefficients par programme et niveau</h3>
        <div class="row">
          <label style="min-width:260px">Programme
            <p-select [options]="programOptions" [(ngModel)]="selectedProgramId" optionLabel="label" optionValue="id" placeholder="Sélectionner un programme" (onChange)="loadLevelsForProgram()" [style]="{'width':'100%'}" />
          </label>
          <label style="min-width:260px">Niveau
            <p-select [options]="levelOptions" [(ngModel)]="selectedLevelId" optionLabel="label" optionValue="id" placeholder="Sélectionner un niveau" (onChange)="loadCoefficients()" [style]="{'width':'100%'}" />
          </label>
        </div>

        <p-table [value]="coefficients" *ngIf="coefficients.length > 0 && selectedLevelId" size="small">
          <ng-template pTemplate="header">
            <tr><th>Matière</th><th style="width:10rem">Coefficient</th><th style="width:14rem">Action</th></tr>
          </ng-template>
          <ng-template pTemplate="body" let-c>
            <tr>
              <td>{{ getSubjectLibelle(c.subjectId) }}</td>
              <td><input pInputText type="number" step="0.01" min="0" [(ngModel)]="c.coefficient" [name]="'coef_'+c.subjectId" /></td>
              <td class="row-actions">
                <p-button label="Enregistrer" icon="pi pi-check" severity="secondary" size="small" [text]="true" (onClick)="saveCoefficient(c)" />
                <p-button label="Supprimer" icon="pi pi-trash" severity="danger" size="small" [text]="true" *ngIf="isAdmin" (onClick)="deleteCoefficient(c)" />
              </td>
            </tr>
          </ng-template>
        </p-table>
        <p class="empty" *ngIf="selectedLevelId && coefficientsLoaded && coefficients.length === 0">Aucun coefficient pour ce niveau.</p>

        <div class="actions" *ngIf="isAdmin && selectedLevelId && !addingCoefficient">
          <p-button label="Ajouter une matière" icon="pi pi-plus" size="small" (onClick)="addingCoefficient = true" />
        </div>
        <form class="card" *ngIf="addingCoefficient && selectedLevelId" (ngSubmit)="createCoefficient()" style="background:#f9fafb">
          <h4>Ajouter un coefficient</h4>
          <div class="grid">
            <label>Matière
              <p-select [options]="subjectOptions" [(ngModel)]="newCoefficientSubjectId" name="ncs" optionLabel="label" optionValue="id" placeholder="Sélectionner une matière" [style]="{'width':'100%'}" />
            </label>
            <label>Coefficient <input pInputText type="number" step="0.01" min="0" [(ngModel)]="newCoefficientValue" name="ncv" required /></label>
          </div>
          <div class="actions">
            <p-button label="Ajouter" icon="pi pi-check" type="submit" size="small" />
            <p-button label="Annuler" severity="secondary" size="small" (onClick)="addingCoefficient = false" />
          </div>
        </form>
      </div>
    </div>
  `,
  styles: [`
    :host ::ng-deep .p-inputtext { width: 100%; }
    :host ::ng-deep .p-datatable .p-datatable-thead > tr > th { padding: 0.6rem 0.75rem; font-size: 13px; }
    :host ::ng-deep .p-datatable .p-datatable-tbody > tr > td { padding: 0.5rem 0.75rem; font-size: 13px; }
  `]
})
export class SubjectListComponent implements OnInit {
  private readonly subjectService = inject(SubjectService);
  private readonly http = inject(HttpClient);
  private readonly roleService = inject(RoleService);
  private readonly establishmentService = inject(EstablishmentService);

  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }

  etablissementId = '';
  establishments: EstablishmentView[] = [];
  establishmentsLoaded = false;
  subjects: SubjectView[] = [];
  subjectsLoaded = false;
  subjectForm = { code: '', libelle: '', obligatoire: true, actif: true };
  editingSubjectId: string | null = null;
  successMessage = ''; errorMessage = '';

  programs: any[] = [];
  levels: any[] = [];
  selectedProgramId = '';
  selectedLevelId = '';
  coefficients: CoefficientView[] = [];
  coefficientsLoaded = false;
  addingCoefficient = false;
  newCoefficientSubjectId = '';
  newCoefficientValue = 0;

  get programOptions() { return this.programs.map(p => ({ id: p.id, label: `${p.code} - ${p.nom}` })); }
  get levelOptions() { return this.levels.map(l => ({ id: l.id, label: `${l.libelle} (ordre ${l.ordre})` })); }
  get subjectOptions() { return this.subjects.map(s => ({ id: s.id, label: `${s.code} - ${s.libelle}` })); }
  get establishmentOptions() { return this.establishments.map(e => ({ id: e.id, label: e.code ? `${e.nom} (${e.code})` : e.nom })); }

  ngOnInit() { this.loadEstablishments(); }

  private loadEstablishments() {
    this.establishmentService.list().subscribe({
      next: list => {
        this.establishments = list;
        this.establishmentsLoaded = true;
        if (!this.etablissementId && list.length === 1) {
          this.etablissementId = list[0].id;
          this.loadSubjects();
        }
      },
      error: () => { this.establishmentsLoaded = true; this.errorMessage = "Impossible de charger les établissements."; }
    });
  }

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
    this.http.get<any[]>(`/bff/api/programs?etablissementId=${encodeURIComponent(this.etablissementId)}`)
      .subscribe({ next: r => this.programs = r, error: () => this.programs = [] });
  }

  loadLevelsForProgram() {
    this.levels = []; this.selectedLevelId = ''; this.coefficients = [];
    if (!this.selectedProgramId) return;
    this.http.get<any[]>(`/bff/api/programs/${this.selectedProgramId}/levels`)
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
    const body = { etablissementId: this.etablissementId, code: this.subjectForm.code, libelle: this.subjectForm.libelle, obligatoire: this.subjectForm.obligatoire, actif: this.subjectForm.actif };
    const obs = this.editingSubjectId ? this.subjectService.updateSubject(this.editingSubjectId, body) : this.subjectService.createSubject(body);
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

  startEditSubject(s: SubjectView) { this.editingSubjectId = s.id; this.subjectForm = { code: s.code, libelle: s.libelle, obligatoire: s.obligatoire, actif: s.actif }; }
  cancelSubjectEdit() { this.editingSubjectId = null; this.subjectForm = { code: '', libelle: '', obligatoire: true, actif: true }; }

  saveCoefficient(c: CoefficientView) {
    this.errorMessage = '';
    this.subjectService.createCoefficient(this.selectedProgramId, this.selectedLevelId, { matiereId: c.subjectId, coefficient: c.coefficient }).subscribe({
      next: () => { this.successMessage = 'Coefficient enregistré.'; this.loadCoefficients(); },
      error: (e) => this.errorMessage = e?.error?.detail || e?.error?.message || 'Échec.'
    });
  }

  deleteCoefficient(c: CoefficientView) {
    this.errorMessage = '';
    this.subjectService.deleteCoefficient(this.selectedProgramId, this.selectedLevelId, c.subjectId).subscribe({
      next: () => { this.successMessage = 'Coefficient supprimé.'; this.loadCoefficients(); },
      error: (e) => this.errorMessage = e?.error?.detail || e?.error?.message || 'Échec.'
    });
  }

  createCoefficient() {
    this.errorMessage = '';
    this.subjectService.createCoefficient(this.selectedProgramId, this.selectedLevelId, { matiereId: this.newCoefficientSubjectId, coefficient: this.newCoefficientValue }).subscribe({
      next: () => { this.successMessage = 'Coefficient ajouté.'; this.addingCoefficient = false; this.newCoefficientSubjectId = ''; this.newCoefficientValue = 0; this.loadCoefficients(); },
      error: (e) => this.errorMessage = e?.error?.detail || e?.error?.message || 'Échec.'
    });
  }
}

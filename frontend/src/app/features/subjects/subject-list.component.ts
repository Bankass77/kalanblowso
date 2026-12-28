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
  templateUrl: './subject-list.component.html',
  styleUrl: './subject-list.component.scss'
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

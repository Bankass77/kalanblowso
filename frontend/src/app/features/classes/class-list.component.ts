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
import { RoleService } from '../../core/role.service';
import { EstablishmentService, EstablishmentView } from '../../core/establishment.service';

type Tab = 'classes' | 'matieres' | 'inscriptions' | 'groupes';
interface ClassOption { id: string; codeClasse: string; niveauOrdre: number; capacite: number; actif: boolean; programLevelId?: string | null; etablissementId: string; schoolYearId: string; }
interface GroupRow { id: string; schoolClassId: string; code: string; libelle: string; actif: boolean; }
interface ProgramRow { id: string; code: string; nom: string; }
interface LevelRow { id: string; libelle: string; ordre: number; actif: boolean; }

@Component({
  selector: 'app-class-list',
  standalone: true,
  imports: [CommonModule, FormsModule, TableModule, ButtonModule, InputTextModule, CheckboxModule, TagModule, SelectModule],
  templateUrl: './class-list.component.html',
  styleUrl: './class-list.component.scss'
})
export class ClassListComponent implements OnInit {
  private readonly roleService = inject(RoleService);
  private readonly http = inject(HttpClient);
  private readonly establishmentService = inject(EstablishmentService);
  tab: Tab = 'classes';
  filters = { schoolYearId: '', establishmentId: '' };
  classes: ClassOption[] = [];
  groups: GroupRow[] = [];
  programs: ProgramRow[] = [];
  levels: LevelRow[] = [];
  allLevels: LevelRow[] = [];
  establishments: EstablishmentView[] = [];
  schoolYears: Array<{ id: string; libelle: string; actif: boolean }> = [];
  establishmentsLoaded = false;
  selectedClassId = '';
  selectedProgramId = '';
  newGroup = { code: '', libelle: '' };
  classForm = { codeClasse: '', niveauOrdre: 6, capacite: 32, actif: true, programLevelId: '' };
  editingClassId: string | null = null;
  loaded = false; groupsLoaded = false;
  message = ''; error = '';
  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }

  get programOptions() { return [{ id: '', label: '(aucun)' }, ...this.programs.map(p => ({ id: p.id, label: `${p.code} - ${p.nom}` }))]; }
  get levelOptions() { return [{ id: '', label: '(non défini)' }, ...this.levels.map(l => ({ id: l.id, label: `${l.libelle} (ordre ${l.ordre})` }))]; }
  get classOptions() { return this.classes.map(c => ({ id: c.id, label: c.codeClasse })); }
  get establishmentOptions() { return this.establishments.map(e => ({ id: e.id, label: e.code ? `${e.nom} (${e.code})` : e.nom })); }
  get schoolYearOptions() { return this.schoolYears.map(y => ({ id: y.id, label: y.actif ? `${y.libelle} (active)` : y.libelle })); }

  ngOnInit() { this.loadEstablishments(); }

  private loadEstablishments() {
    this.establishmentService.list().subscribe({
      next: list => {
        this.establishments = list;
        this.establishmentsLoaded = true;
        if (!this.filters.establishmentId && list.length === 1) {
          this.filters.establishmentId = list[0].id;
          this.onEstablishmentChange();
        }
      },
      error: () => { this.establishmentsLoaded = true; this.error = "Impossible de charger les établissements."; }
    });
  }

  onEstablishmentChange() {
    this.filters.schoolYearId = '';
    this.schoolYears = [];
    this.classes = [];
    this.loaded = false;
    this.programs = [];
    this.selectedClassId = '';
    this.groups = [];
    this.loadSchoolYears();
    this.loadPrograms();
  }

  private loadSchoolYears() {
    if (!this.filters.establishmentId) return;
    this.http.get<Array<{id: string; libelle: string; actif: boolean}>>(`/bff/api/school-years?etablissementId=${encodeURIComponent(this.filters.establishmentId)}`)
      .subscribe({
        next: ys => {
          this.schoolYears = ys;
          const active = ys.find(y => y.actif);
          if (active) { this.filters.schoolYearId = active.id; }
          else if (ys.length === 1) { this.filters.schoolYearId = ys[0].id; }
        },
        error: () => { this.schoolYears = []; }
      });
  }

  loadAll() { this.loadClasses(); this.loadPrograms(); }
  loadClasses() {
    this.loaded = false;
    if (!this.filters.schoolYearId || !this.filters.establishmentId) { this.classes = []; return; }
    this.http.get<ClassOption[]>(`/bff/api/school-classes?establishmentId=${encodeURIComponent(this.filters.establishmentId)}&schoolYearId=${encodeURIComponent(this.filters.schoolYearId)}`)
      .subscribe({ next: r => { this.classes = r; this.loaded = true; this.groups = []; this.groupsLoaded = false; }, error: () => { this.classes = []; this.loaded = true; this.error = 'Impossible de charger les classes.'; } });
  }
  loadPrograms() {
    if (!this.filters.establishmentId) { this.programs = []; return; }
    this.http.get<ProgramRow[]>(`/bff/api/programs?etablissementId=${encodeURIComponent(this.filters.establishmentId)}`)
      .subscribe({ next: r => { this.programs = r; this.loadAllLevels(); }, error: () => { this.programs = []; } });
  }
  loadAllLevels() {
    this.allLevels = [];
    for (const p of this.programs) {
      this.http.get<LevelRow[]>(`/bff/api/programs/${p.id}/levels`).subscribe({ next: ls => { this.allLevels = [...this.allLevels, ...ls]; } });
    }
  }
  loadLevels() {
    if (!this.selectedProgramId) { this.levels = []; this.classForm.programLevelId = ''; return; }
    this.http.get<LevelRow[]>(`/bff/api/programs/${this.selectedProgramId}/levels`).subscribe({ next: r => this.levels = r });
  }
  levelLabel(id?: string | null) {
    if (!id) return '(non défini)';
    const l = this.allLevels.find(x => x.id === id);
    return l ? `${l.libelle} (ordre ${l.ordre})` : id;
  }
  saveClass() {
    this.message = ''; this.error = '';
    const payload = { etablissementId: this.filters.establishmentId, codeClasse: this.classForm.codeClasse, niveauOrdre: Number(this.classForm.niveauOrdre), schoolYearId: this.filters.schoolYearId, capacite: Number(this.classForm.capacite), programLevelId: this.classForm.programLevelId || null, actif: this.classForm.actif };
    if (this.editingClassId) {
      this.http.put(`/bff/api/school-classes/${this.editingClassId}`, payload).subscribe({
        next: () => { this.message = 'Classe modifiée.'; this.cancelEdit(); this.loadClasses(); },
        error: (e) => this.error = e?.error?.detail || e?.error?.message || 'Modification impossible.'
      });
      return;
    }
    this.http.post('/bff/api/school-classes', payload).subscribe({
      next: () => { this.message = 'Classe créée.'; this.classForm = { codeClasse: '', niveauOrdre: 6, capacite: 32, actif: true, programLevelId: '' }; this.loadClasses(); },
      error: (e) => this.error = e?.error?.detail || e?.error?.message || 'Création impossible.'
    });
  }
  startEdit(c: ClassOption) {
    this.editingClassId = c.id;
    this.classForm = { codeClasse: c.codeClasse, niveauOrdre: c.niveauOrdre, capacite: c.capacite, actif: c.actif, programLevelId: c.programLevelId || '' };
    this.selectedProgramId = '';
    this.levels = this.allLevels;
    this.message = ''; this.error = '';
  }
  cancelEdit() { this.editingClassId = null; this.classForm = { codeClasse: '', niveauOrdre: 6, capacite: 32, actif: true, programLevelId: '' }; }

  loadGroups() {
    this.groupsLoaded = false; this.message = ''; this.error = '';
    if (!this.selectedClassId) { this.groups = []; return; }
    this.http.get<GroupRow[]>(`/bff/api/pedagogical-groups?schoolClassId=${encodeURIComponent(this.selectedClassId)}`)
      .subscribe({ next: r => { this.groups = r; this.groupsLoaded = true; }, error: () => { this.groups = []; this.groupsLoaded = true; } });
  }
  createGroup() {
    this.message = ''; this.error = '';
    this.http.post('/bff/api/pedagogical-groups', { schoolClassId: this.selectedClassId, code: this.newGroup.code, libelle: this.newGroup.libelle })
      .subscribe({
        next: () => { this.message = 'Groupe créé.'; this.newGroup = { code: '', libelle: '' }; this.loadGroups(); },
        error: (e) => { this.error = e?.error?.detail || e?.error?.message || 'Échec de création du groupe.'; }
      });
  }
}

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
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Classes et matières</h2>
        <p class="muted">Gestion des classes (niveau programme choisi par l'admin).</p>
      </div>

      <p class="feedback feedback--success" *ngIf="message">{{ message }}</p>
      <p class="feedback feedback--error" *ngIf="error">{{ error }}</p>

      <div class="card">
        <div class="row">
          <label style="min-width:280px">Établissement
            <p-select [options]="establishmentOptions" [(ngModel)]="filters.establishmentId" optionLabel="label" optionValue="id"
              placeholder="Sélectionner un établissement" (onChange)="onEstablishmentChange()" [style]="{'width':'100%'}" />
          </label>
          <label style="min-width:280px">Année scolaire
            <p-select [options]="schoolYearOptions" [(ngModel)]="filters.schoolYearId" optionLabel="label" optionValue="id"
              placeholder="Sélectionner une année scolaire" [style]="{'width':'100%'}" />
          </label>
          <div class="actions"><p-button label="Charger" icon="pi pi-search" (onClick)="loadAll()" size="small" /></div>
        </div>
        <p class="empty" *ngIf="establishments.length === 0 && establishmentsLoaded">Aucun établissement disponible.</p>
      </div>

      <div class="tabs" role="tablist" aria-label="Rubriques">
        <button type="button" class="tab-btn" [class.active]="tab==='classes'" (click)="tab='classes'">Classes</button>
        <button type="button" class="tab-btn" [class.active]="tab==='matieres'" (click)="tab='matieres'">Matières</button>
        <button type="button" class="tab-btn" [class.active]="tab==='inscriptions'" (click)="tab='inscriptions'">Inscriptions</button>
        <button type="button" class="tab-btn" [class.active]="tab==='groupes'" (click)="tab='groupes'">Groupes pédagogiques</button>
      </div>

      <div class="card" *ngIf="tab==='classes'">
        <h3>Classes</h3>

        <form class="row" (ngSubmit)="saveClass()" *ngIf="isAdmin && filters.establishmentId && filters.schoolYearId">
          <label>Code <input pInputText [(ngModel)]="classForm.codeClasse" name="ccode" required /></label>
          <label style="max-width:110px">Niveau (ordre) <input pInputText type="number" [(ngModel)]="classForm.niveauOrdre" name="cordre" required /></label>
          <label style="max-width:110px">Capacité <input pInputText type="number" min="1" max="32" [(ngModel)]="classForm.capacite" name="ccap" required /></label>
          <label style="min-width:200px">Programme
            <p-select [options]="programOptions" [(ngModel)]="selectedProgramId" name="cprog" optionLabel="label" optionValue="id" placeholder="(aucun)" (onChange)="loadLevels()" [style]="{'width':'100%'}" />
          </label>
          <label style="min-width:200px">Niveau programme
            <p-select [options]="levelOptions" [(ngModel)]="classForm.programLevelId" name="clevel" optionLabel="label" optionValue="id" placeholder="(non défini)" [style]="{'width':'100%'}" />
          </label>
          <label class="check" *ngIf="editingClassId" style="padding-top:22px"><p-checkbox [(ngModel)]="classForm.actif" name="cactif" [binary]="true" inputId="cactif" /> <span>Actif</span></label>
          <div class="actions">
            <p-button [label]="editingClassId ? 'Enregistrer' : 'Créer la classe'" icon="pi pi-check" type="submit" size="small" />
            <p-button label="Annuler" severity="secondary" size="small" *ngIf="editingClassId" (onClick)="cancelEdit()" />
          </div>
        </form>

        <p class="empty" *ngIf="!filters.schoolYearId || !filters.establishmentId">Sélectionnez un établissement et une année scolaire puis chargez.</p>
        <p-table [value]="classes" *ngIf="classes.length>0" size="small" [rowHover]="true">
          <ng-template pTemplate="header">
            <tr><th>Code</th><th>Ordre</th><th>Capacité</th><th>Niveau programme</th><th>Statut</th><th *ngIf="isAdmin">Actions</th></tr>
          </ng-template>
          <ng-template pTemplate="body" let-c>
            <tr>
              <td>{{c.codeClasse}}</td><td>{{c.niveauOrdre}}</td><td>{{c.capacite}}</td>
              <td>{{ levelLabel(c.programLevelId) }}</td>
              <td><p-tag [value]="c.actif ? 'Active' : 'Inactive'" [severity]="c.actif ? 'success' : 'secondary'" /></td>
              <td *ngIf="isAdmin"><p-button label="Modifier" icon="pi pi-pencil" severity="secondary" size="small" [text]="true" (onClick)="startEdit(c)" /></td>
            </tr>
          </ng-template>
        </p-table>
        <p class="empty" *ngIf="filters.schoolYearId && filters.establishmentId && classes.length===0 && loaded">Aucune classe trouvée pour ce contexte.</p>
      </div>

      <div class="card" *ngIf="tab==='matieres'">
        <h3>Matières</h3>
        <p class="empty">Gérez les matières depuis l'écran "Matières et coefficients".</p>
      </div>

      <div class="card" *ngIf="tab==='inscriptions'">
        <h3>Inscriptions</h3>
        <p class="muted">Utilisez l'écran "Inscriptions" pour la gestion administrative des dossiers.</p>
      </div>

      <div class="card" *ngIf="tab==='groupes'">
        <h3>Groupes pédagogiques</h3>
        <label style="max-width:320px">Classe
          <p-select [options]="classOptions" [(ngModel)]="selectedClassId" optionLabel="label" optionValue="id" placeholder="Sélectionner une classe" (onChange)="loadGroups()" [style]="{'width':'100%'}" />
        </label>
        <form class="row" (ngSubmit)="createGroup()" *ngIf="isAdmin && selectedClassId">
          <label>Code <input pInputText [(ngModel)]="newGroup.code" name="gcode" required /></label>
          <label>Libellé <input pInputText [(ngModel)]="newGroup.libelle" name="glibelle" required /></label>
          <div class="actions"><p-button label="Créer le groupe" icon="pi pi-plus" type="submit" size="small" /></div>
        </form>
        <p-table [value]="groups" *ngIf="groups.length>0" size="small">
          <ng-template pTemplate="header"><tr><th>Code</th><th>Libellé</th><th>Statut</th></tr></ng-template>
          <ng-template pTemplate="body" let-g>
            <tr><td>{{g.code}}</td><td>{{g.libelle}}</td><td><p-tag [value]="g.actif ? 'Actif' : 'Inactif'" [severity]="g.actif ? 'success' : 'secondary'" /></td></tr>
          </ng-template>
        </p-table>
        <p class="empty" *ngIf="selectedClassId && groups.length===0 && groupsLoaded">Aucun groupe pédagogique pour cette classe.</p>
        <p class="empty" *ngIf="!selectedClassId">Sélectionnez une classe pour consulter les groupes.</p>
      </div>
    </div>
  `,
  styles: [`
    :host ::ng-deep .p-inputtext { width: 100%; }
    :host ::ng-deep .p-datatable .p-datatable-thead > tr > th { padding: 0.6rem 0.75rem; font-size: 13px; }
    :host ::ng-deep .p-datatable .p-datatable-tbody > tr > td { padding: 0.5rem 0.75rem; font-size: 13px; }
    .tabs { display:flex; gap:6px; flex-wrap:wrap; }
    .tab-btn { min-height:34px; padding:6px 12px; border:1px solid #d1d5db; background:#fff; border-radius:6px; cursor:pointer; font-size:13px; color:#374151; }
    .tab-btn.active { background:#3b82f6; color:#fff; border-color:#3b82f6; font-weight:600; }
  `]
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

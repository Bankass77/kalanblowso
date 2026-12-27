import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { RoleService } from '../../core/role.service';

type Tab = 'classes' | 'matieres' | 'inscriptions' | 'groupes';
interface ClassOption { id: string; codeClasse: string; niveauOrdre: number; capacite: number; actif: boolean; programLevelId?: string | null; etablissementId: string; schoolYearId: string; }
interface GroupRow { id: string; schoolClassId: string; code: string; libelle: string; actif: boolean; }
interface ProgramRow { id: string; code: string; nom: string; }
interface LevelRow { id: string; libelle: string; ordre: number; actif: boolean; }

@Component({
  selector: 'app-class-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Classes et matières</h2>
        <p class="muted">Gestion des classes (niveau programme choisi par l'admin).</p>
      </div>

      <p class="feedback feedback--success" *ngIf="message">{{ message }}</p>
      <p class="feedback feedback--error" *ngIf="error">{{ error }}</p>

      <div class="filters card">
        <label>Année académique (ID) <input [(ngModel)]="filters.schoolYearId" placeholder="UUID année scolaire" /></label>
        <label>Établissement (ID) <input [(ngModel)]="filters.establishmentId" placeholder="UUID établissement" /></label>
        <div class="actions"><button type="button" (click)="loadAll()">Charger</button></div>
      </div>

      <div class="tabs" role="tablist" aria-label="Rubriques">
        <button type="button" [class.active]="tab==='classes'" (click)="tab='classes'">Classes</button>
        <button type="button" [class.active]="tab==='matieres'" (click)="tab='matieres'">Matières</button>
        <button type="button" [class.active]="tab==='inscriptions'" (click)="tab='inscriptions'">Inscriptions</button>
        <button type="button" [class.active]="tab==='groupes'" (click)="tab='groupes'">Groupes pédagogiques</button>
      </div>

      <div class="card" *ngIf="tab==='classes'">
        <h3>Classes</h3>

        <form class="row" (ngSubmit)="saveClass()" *ngIf="isAdmin && filters.establishmentId && filters.schoolYearId">
          <label>Code <input [(ngModel)]="classForm.codeClasse" name="ccode" required /></label>
          <label>Niveau (ordre) <input type="number" [(ngModel)]="classForm.niveauOrdre" name="cordre" required /></label>
          <label>Capacité <input type="number" min="1" max="32" [(ngModel)]="classForm.capacite" name="ccap" required /></label>
          <label>Programme
            <select [(ngModel)]="selectedProgramId" name="cprog" (change)="loadLevels()">
              <option value="">(aucun)</option>
              <option *ngFor="let p of programs" [value]="p.id">{{p.code}} - {{p.nom}}</option>
            </select>
          </label>
          <label>Niveau programme
            <select [(ngModel)]="classForm.programLevelId" name="clevel">
              <option value="">(non défini)</option>
              <option *ngFor="let l of levels" [value]="l.id">{{l.libelle}} (ordre {{l.ordre}})</option>
            </select>
          </label>
          <label class="check" *ngIf="editingClassId"><input type="checkbox" [(ngModel)]="classForm.actif" name="cactif" /> Actif</label>
          <div class="actions">
            <button type="submit">{{ editingClassId ? 'Enregistrer' : 'Créer la classe' }}</button>
            <button type="button" class="secondary" *ngIf="editingClassId" (click)="cancelEdit()">Annuler</button>
          </div>
        </form>

        <p class="empty" *ngIf="!filters.schoolYearId || !filters.establishmentId">Sélectionnez une année académique et un établissement puis chargez.</p>
        <table class="table" *ngIf="classes.length>0">
          <thead><tr><th>Code</th><th>Ordre</th><th>Capacité</th><th>Niveau programme</th><th>Active</th><th *ngIf="isAdmin">Actions</th></tr></thead>
          <tbody>
            <tr *ngFor="let c of classes">
              <td>{{c.codeClasse}}</td><td>{{c.niveauOrdre}}</td><td>{{c.capacite}}</td>
              <td>{{ levelLabel(c.programLevelId) }}</td>
              <td>{{c.actif ? 'Oui':'Non'}}</td>
              <td *ngIf="isAdmin"><button type="button" class="secondary" (click)="startEdit(c)">Modifier</button></td>
            </tr>
          </tbody>
        </table>
        <p class="empty" *ngIf="filters.schoolYearId && filters.establishmentId && classes.length===0 && loaded">Aucune classe trouvée pour ce contexte.</p>
      </div>

      <div class="card" *ngIf="tab==='matieres'">
        <h3>Matières</h3>
        <p class="empty">Aucune matière disponible. Référentiel matières non branché (API à confirmer).</p>
      </div>

      <div class="card" *ngIf="tab==='inscriptions'">
        <h3>Inscriptions</h3>
        <p class="muted">Utilisez l'écran "Inscriptions" pour la gestion administrative des dossiers.</p>
      </div>

      <div class="card" *ngIf="tab==='groupes'">
        <h3>Groupes pédagogiques</h3>
        <label>Classe
          <select [(ngModel)]="selectedClassId" (change)="loadGroups()">
            <option value="">Sélectionner une classe</option>
            <option *ngFor="let c of classes" [value]="c.id">{{c.codeClasse}}</option>
          </select>
        </label>
        <form class="row" (ngSubmit)="createGroup()" *ngIf="isAdmin && selectedClassId">
          <label>Code <input [(ngModel)]="newGroup.code" name="gcode" required /></label>
          <label>Libellé <input [(ngModel)]="newGroup.libelle" name="glibelle" required /></label>
          <button type="submit">Créer le groupe</button>
        </form>
        <table class="table" *ngIf="groups.length>0">
          <thead><tr><th>Code</th><th>Libellé</th><th>Actif</th></tr></thead>
          <tbody><tr *ngFor="let g of groups"><td>{{g.code}}</td><td>{{g.libelle}}</td><td>{{g.actif ? 'Oui':'Non'}}</td></tr></tbody>
        </table>
        <p class="empty" *ngIf="selectedClassId && groups.length===0 && groupsLoaded">Aucun groupe pédagogique pour cette classe.</p>
        <p class="empty" *ngIf="!selectedClassId">Sélectionnez une classe pour consulter les groupes.</p>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} h2,h3{margin:0;color:#1f5eff} .muted{margin:0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;display:grid;gap:12px}
    .filters{grid-template-columns:repeat(auto-fit,minmax(180px,1fr))}
    label{display:grid;gap:6px;font-size:14px;font-weight:600}
    input,select{padding:10px;border:1px solid #cfd7e3;border-radius:8px;min-height:40px}
    .tabs{display:flex;gap:8px;flex-wrap:wrap}
    .tabs button{min-height:40px;padding:8px 14px;border:1px solid #cfd7e3;background:#fff;border-radius:8px;cursor:pointer}
    .tabs button.active{background:#1f5eff;color:#fff;border-color:#1f5eff}
    .row{display:flex;gap:12px;align-items:end;flex-wrap:wrap}
    .actions,.row-actions{display:flex;gap:8px;align-items:end;flex-wrap:wrap}
    button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;width:fit-content}
    button.secondary{background:#eef2f7;color:#1a1a1a}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
    .empty{margin:0;color:#666}
    .feedback { margin: 0; padding: 10px 12px; border-radius: 8px; }
    .feedback--success { background: #e8f5e9; color: #1e7a3a; }
    .feedback--error { background: #fdecea; color: #b42318; }
    .check { align-items: center; grid-template-columns: auto 1fr; }
  `]
})
export class ClassListComponent {
  private readonly roleService = inject(RoleService);
  private readonly http = inject(HttpClient);
  tab: Tab = 'classes';
  filters = { schoolYearId: '', establishmentId: '' };
  classes: ClassOption[] = [];
  groups: GroupRow[] = [];
  programs: ProgramRow[] = [];
  levels: LevelRow[] = [];
  allLevels: LevelRow[] = [];
  selectedClassId = '';
  selectedProgramId = '';
  newGroup = { code: '', libelle: '' };
  classForm = { codeClasse: '', niveauOrdre: 6, capacite: 32, actif: true, programLevelId: '' };
  editingClassId: string | null = null;
  loaded = false; groupsLoaded = false;
  message = ''; error = '';
  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }

  loadAll() { this.loadClasses(); this.loadPrograms(); }
  loadClasses() {
    this.loaded = false;
    if (!this.filters.schoolYearId || !this.filters.establishmentId) { this.classes = []; return; }
    this.http.get<ClassOption[]>(`/api/school-classes?establishmentId=${encodeURIComponent(this.filters.establishmentId)}&schoolYearId=${encodeURIComponent(this.filters.schoolYearId)}`)
      .subscribe({ next: r => { this.classes = r; this.loaded = true; this.groups = []; this.groupsLoaded = false; }, error: () => { this.classes = []; this.loaded = true; this.error = 'Impossible de charger les classes.'; } });
  }
  loadPrograms() {
    if (!this.filters.establishmentId) { this.programs = []; return; }
    this.http.get<ProgramRow[]>(`/api/programs?etablissementId=${encodeURIComponent(this.filters.establishmentId)}`)
      .subscribe({ next: r => { this.programs = r; this.loadAllLevels(); }, error: () => { this.programs = []; } });
  }
  loadAllLevels() {
    this.allLevels = [];
    for (const p of this.programs) {
      this.http.get<LevelRow[]>(`/api/programs/${p.id}/levels`).subscribe({ next: ls => { this.allLevels = [...this.allLevels, ...ls]; } });
    }
  }
  loadLevels() {
    if (!this.selectedProgramId) { this.levels = []; this.classForm.programLevelId = ''; return; }
    this.http.get<LevelRow[]>(`/api/programs/${this.selectedProgramId}/levels`).subscribe({ next: r => this.levels = r });
  }
  levelLabel(id?: string | null) {
    if (!id) return '(non défini)';
    const l = this.allLevels.find(x => x.id === id);
    return l ? `${l.libelle} (ordre ${l.ordre})` : id;
  }
  saveClass() {
    this.message = ''; this.error = '';
    const payload = {
      etablissementId: this.filters.establishmentId,
      codeClasse: this.classForm.codeClasse,
      niveauOrdre: Number(this.classForm.niveauOrdre),
      schoolYearId: this.filters.schoolYearId,
      capacite: Number(this.classForm.capacite),
      programLevelId: this.classForm.programLevelId || null,
      actif: this.classForm.actif
    };
    if (this.editingClassId) {
      this.http.put(`/api/school-classes/${this.editingClassId}`, payload).subscribe({
        next: () => { this.message = 'Classe modifiée.'; this.cancelEdit(); this.loadClasses(); },
        error: (e) => this.error = e?.error?.detail || e?.error?.message || 'Modification impossible.'
      });
      return;
    }
    this.http.post('/api/school-classes', payload).subscribe({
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
    this.http.get<GroupRow[]>(`/api/pedagogical-groups?schoolClassId=${encodeURIComponent(this.selectedClassId)}`)
      .subscribe({ next: r => { this.groups = r; this.groupsLoaded = true; }, error: () => { this.groups = []; this.groupsLoaded = true; } });
  }
  createGroup() {
    this.message = ''; this.error = '';
    this.http.post('/api/pedagogical-groups', { schoolClassId: this.selectedClassId, code: this.newGroup.code, libelle: this.newGroup.libelle })
      .subscribe({
        next: () => { this.message = 'Groupe créé.'; this.newGroup = { code: '', libelle: '' }; this.loadGroups(); },
        error: (e) => { this.error = e?.error?.detail || e?.error?.message || 'Échec de création du groupe.'; }
      });
  }
}

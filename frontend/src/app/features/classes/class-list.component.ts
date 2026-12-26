import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { RoleService } from '../../core/role.service';

type Tab = 'classes' | 'matieres' | 'inscriptions' | 'groupes';
interface ClassOption { id: string; codeClasse: string; niveauOrdre: number; capacite: number; actif: boolean; }
interface GroupRow { id: string; schoolClassId: string; code: string; libelle: string; actif: boolean; }

@Component({
  selector: 'app-class-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Classes et matières</h2>
        <p class="muted">Espace de gestion pédagogique (données réelles uniquement).</p>
      </div>

      <div class="kpis">
        <div class="kpi"><span class="kpi__label">Classes</span><strong>{{ classes.length }}</strong></div>
        <div class="kpi"><span class="kpi__label">Élèves inscrits</span><strong>{{ 0 }}</strong></div>
        <div class="kpi"><span class="kpi__label">Matières</span><strong>{{ 0 }}</strong></div>
        <div class="kpi"><span class="kpi__label">Groupes pédagogiques</span><strong>{{ groups.length }}</strong></div>
      </div>

      <div class="filters card">
        <label>Année académique <input [(ngModel)]="filters.schoolYearId" placeholder="Référence année scolaire" /></label>
        <label>Établissement <input [(ngModel)]="filters.establishmentId" placeholder="Référence établissement" /></label>
        <div class="actions"><button type="button" (click)="loadClasses()">Charger les classes</button></div>
      </div>

      <div class="tabs" role="tablist" aria-label="Rubriques">
        <button type="button" [class.active]="tab==='classes'" (click)="tab='classes'">Classes</button>
        <button type="button" [class.active]="tab==='matieres'" (click)="tab='matieres'">Matières</button>
        <button type="button" [class.active]="tab==='inscriptions'" (click)="tab='inscriptions'">Inscriptions</button>
        <button type="button" [class.active]="tab==='groupes'" (click)="tab='groupes'">Groupes pédagogiques</button>
      </div>

      <div class="card" *ngIf="tab==='classes'">
        <h3>Classes</h3>
        <p class="empty" *ngIf="!filters.schoolYearId || !filters.establishmentId">Sélectionnez une année académique et un établissement puis chargez.</p>
        <table class="table" *ngIf="classes.length>0">
          <thead><tr><th>Code</th><th>Niveau</th><th>Capacité</th><th>Active</th></tr></thead>
          <tbody><tr *ngFor="let c of classes"><td>{{c.codeClasse}}</td><td>{{c.niveauOrdre}}</td><td>{{c.capacite}}</td><td>{{c.actif ? 'Oui':'Non'}}</td></tr></tbody>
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
        <p class="ok" *ngIf="message">{{message}}</p>
        <p class="error" *ngIf="error">{{error}}</p>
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
    .kpis{display:grid;grid-template-columns:repeat(auto-fit,minmax(160px,1fr));gap:12px}
    .kpi{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;display:grid;gap:6px}
    .kpi__label{color:#555;font-size:14px} .kpi strong{font-size:24px;color:#1f5eff}
    .filters{grid-template-columns:repeat(auto-fit,minmax(180px,1fr))}
    label{display:grid;gap:6px;font-size:14px;font-weight:600}
    input,select{padding:10px;border:1px solid #cfd7e3;border-radius:8px;min-height:40px}
    .tabs{display:flex;gap:8px;flex-wrap:wrap}
    .tabs button{min-height:40px;padding:8px 14px;border:1px solid #cfd7e3;background:#fff;border-radius:8px;cursor:pointer}
    .tabs button.active{background:#1f5eff;color:#fff;border-color:#1f5eff}
    .row{display:flex;gap:12px;align-items:end;flex-wrap:wrap}
    .actions{display:flex;align-items:end}
    button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;width:fit-content}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
    .empty{margin:0;color:#666} .ok{color:#1e7a3a;font-size:14px} .error{color:#b42318;font-size:14px}
  `]
})
export class ClassListComponent {
  private readonly roleService = inject(RoleService);
  private readonly http = inject(HttpClient);
  tab: Tab = 'classes';
  filters = { schoolYearId: '', establishmentId: '' };
  classes: ClassOption[] = [];
  groups: GroupRow[] = [];
  selectedClassId = '';
  newGroup = { code: '', libelle: '' };
  loaded = false; groupsLoaded = false;
  message = ''; error = '';
  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }

  loadClasses() {
    this.loaded = false;
    if (!this.filters.schoolYearId || !this.filters.establishmentId) { this.classes = []; return; }
    this.http.get<ClassOption[]>(`/api/school-classes?establishmentId=${encodeURIComponent(this.filters.establishmentId)}&schoolYearId=${encodeURIComponent(this.filters.schoolYearId)}`)
      .subscribe({ next: r => { this.classes = r; this.loaded = true; this.groups = []; this.groupsLoaded = false; }, error: () => { this.classes = []; this.loaded = true; } });
  }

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

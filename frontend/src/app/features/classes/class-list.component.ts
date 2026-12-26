import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RoleService } from '../../core/role.service';

type Tab = 'classes' | 'matieres' | 'inscriptions' | 'groupes';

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
        <div class="kpi"><span class="kpi__label">Classes</span><strong>{{ counts.classes }}</strong></div>
        <div class="kpi"><span class="kpi__label">Élèves inscrits</span><strong>{{ counts.eleves }}</strong></div>
        <div class="kpi"><span class="kpi__label">Matières</span><strong>{{ counts.matieres }}</strong></div>
        <div class="kpi"><span class="kpi__label">Groupes pédagogiques</span><strong>{{ counts.groupes }}</strong></div>
      </div>

      <div class="filters card">
        <label>Année académique <input [(ngModel)]="filters.schoolYearId" placeholder="Référence année scolaire" /></label>
        <label>Établissement <input [(ngModel)]="filters.establishmentId" placeholder="Référence établissement" /></label>
        <label>Cycle
          <select [(ngModel)]="filters.cycle">
            <option value="">Tous</option><option>Fondamental 1</option><option>Fondamental 2</option><option>Secondaire</option>
          </select>
        </label>
        <label>Niveau <input [(ngModel)]="filters.niveau" placeholder="Ex: 6e / 7e" /></label>
      </div>

      <div class="tabs" role="tablist" aria-label="Rubriques">
        <button type="button" [class.active]="tab==='classes'" (click)="tab='classes'">Classes</button>
        <button type="button" [class.active]="tab==='matieres'" (click)="tab='matieres'">Matières</button>
        <button type="button" [class.active]="tab==='inscriptions'" (click)="tab='inscriptions'">Inscriptions</button>
        <button type="button" [class.active]="tab==='groupes'" (click)="tab='groupes'">Groupes pédagogiques</button>
      </div>

      <div class="card" *ngIf="tab==='classes'">
        <h3>Classes</h3>
        <p class="empty" *ngIf="!filters.schoolYearId">Aucune année académique sélectionnée. Renseignez la référence d'année pour charger les classes.</p>
        <p class="empty" *ngIf="filters.schoolYearId">Aucune classe chargée. Le branchement API liste des classes sera effectué (endpoint existant à connecter).</p>
      </div>

      <div class="card" *ngIf="tab==='matieres'">
        <h3>Matières</h3>
        <p class="empty">Aucune matière disponible. Le référentiel matières doit être branché (API à confirmer).</p>
      </div>

      <div class="card" *ngIf="tab==='inscriptions'">
        <h3>Inscriptions</h3>
        <p class="muted">Utilisez l'écran "Inscriptions" pour la gestion administrative des dossiers.</p>
        <p class="empty">Aucun indicateur chargé ici. Sélectionnez une année académique puis utilisez l'écran Inscriptions.</p>
      </div>

      <div class="card" *ngIf="tab==='groupes'">
        <h3>Groupes pédagogiques</h3>
        <p class="empty">Aucun groupe pédagogique. Fonctionnalité absente (modèle/API à créer après arbitrage validé A5).</p>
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
    .empty{margin:0;color:#666}
  `]
})
export class ClassListComponent {
  private readonly roleService = inject(RoleService);
  tab: Tab = 'classes';
  filters = { schoolYearId: '', establishmentId: '', cycle: '', niveau: '' };
  counts = { classes: 0, eleves: 0, matieres: 0, groupes: 0 };
  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }
}

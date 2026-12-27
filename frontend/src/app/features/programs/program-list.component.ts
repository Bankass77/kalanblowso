import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { RoleService } from '../../core/role.service';

interface ProgramRow { id: string; code: string; nom: string; etablissementId: string; actif: boolean; }
interface LevelRow { id: string; programId: string; libelle: string; ordre: number; actif: boolean; }

@Component({
  selector: 'app-program-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Programmes et niveaux</h2>
        <p class="muted">Convention : niveau « 3e » = ordre 3. Données réelles uniquement.</p>
      </div>

      <p class="feedback feedback--success" *ngIf="successMessage">{{ successMessage }}</p>
      <p class="feedback feedback--error" *ngIf="errorMessage">{{ errorMessage }}</p>

      <div class="card filters">
        <label>Établissement (ID)
          <input [(ngModel)]="etablissementId" placeholder="UUID établissement" />
        </label>
        <div class="actions"><button type="button" (click)="loadPrograms()">Charger les programmes</button></div>
      </div>

      <form class="card form" (ngSubmit)="saveProgram()" *ngIf="isAdmin">
        <h3>{{ editingProgramId ? 'Modifier le programme' : 'Créer un programme' }}</h3>
        <div class="grid">
          <label>Code <input [(ngModel)]="programForm.code" name="pcode" required /></label>
          <label>Nom <input [(ngModel)]="programForm.nom" name="pnom" required /></label>
          <label class="check" *ngIf="editingProgramId"><input type="checkbox" [(ngModel)]="programForm.actif" name="pactif" /> Actif</label>
        </div>
        <div class="actions">
          <button type="submit">{{ editingProgramId ? 'Enregistrer' : 'Créer' }}</button>
          <button type="button" class="secondary" *ngIf="editingProgramId" (click)="cancelProgramEdit()">Annuler</button>
        </div>
      </form>

      <div class="card">
        <h3>Programmes</h3>
        <table class="table" *ngIf="programs.length > 0">
          <thead><tr><th>Code</th><th>Nom</th><th>Actif</th><th>Actions</th></tr></thead>
          <tbody>
            <tr *ngFor="let p of programs" [class.selected]="selectedProgram?.id === p.id">
              <td>{{ p.code }}</td>
              <td>{{ p.nom }}</td>
              <td>{{ p.actif ? 'Oui' : 'Non' }}</td>
              <td class="row-actions">
                <button type="button" class="secondary" (click)="selectProgram(p)">Niveaux</button>
                <button type="button" class="secondary" *ngIf="isAdmin" (click)="startEditProgram(p)">Modifier</button>
                <button type="button" class="danger" *ngIf="isAdmin" (click)="deleteProgram(p)">Supprimer</button>
              </td>
            </tr>
          </tbody>
        </table>
        <p class="empty" *ngIf="loaded && programs.length === 0">Aucun programme pour cet établissement.</p>
        <p class="empty" *ngIf="!loaded">Chargez un établissement pour voir les programmes.</p>
      </div>

      <div class="card" *ngIf="selectedProgram">
        <h3>Niveaux — {{ selectedProgram.code }} ({{ selectedProgram.nom }})</h3>

        <form class="row" (ngSubmit)="saveLevel()" *ngIf="isAdmin">
          <label>Libellé <input [(ngModel)]="levelForm.libelle" name="llibelle" placeholder="ex: 3e" required /></label>
          <label>Ordre <input [(ngModel)]="levelForm.ordre" name="lordre" type="number" min="1" required /></label>
          <label class="check" *ngIf="editingLevelId"><input type="checkbox" [(ngModel)]="levelForm.actif" name="lactif" /> Actif</label>
          <div class="actions">
            <button type="submit">{{ editingLevelId ? 'Enregistrer niveau' : 'Ajouter niveau' }}</button>
            <button type="button" class="secondary" *ngIf="editingLevelId" (click)="cancelLevelEdit()">Annuler</button>
          </div>
        </form>

        <table class="table" *ngIf="levels.length > 0">
          <thead><tr><th>Libellé</th><th>Ordre</th><th>Actif</th><th *ngIf="isAdmin">Actions</th></tr></thead>
          <tbody>
            <tr *ngFor="let l of levels">
              <td>{{ l.libelle }}</td>
              <td>{{ l.ordre }}</td>
              <td>{{ l.actif ? 'Oui' : 'Non' }}</td>
              <td class="row-actions" *ngIf="isAdmin">
                <button type="button" class="secondary" (click)="startEditLevel(l)">Modifier</button>
                <button type="button" class="danger" (click)="deleteLevel(l)">Supprimer</button>
              </td>
            </tr>
          </tbody>
        </table>
        <p class="empty" *ngIf="levelsLoaded && levels.length === 0">Aucun niveau pour ce programme.</p>
      </div>
    </div>
  `,
  styles: [`
    .page { display: grid; gap: 16px; }
    .page__header h2, h3 { margin: 0; color: #1f5eff; }
    .muted { margin: 0; color: #555; }
    .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 10px; padding: 16px; display: grid; gap: 12px; }
    .filters { grid-template-columns: minmax(260px, 420px) auto; align-items: end; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 12px; }
    .row { display: flex; gap: 12px; align-items: end; flex-wrap: wrap; }
    label { display: grid; gap: 6px; font-size: 14px; font-weight: 600; }
    input { padding: 10px; border: 1px solid #cfd7e3; border-radius: 8px; min-height: 40px; font-size: 14px; }
    .check { align-items: center; grid-template-columns: auto 1fr; margin-top: 28px; }
    .actions, .row-actions { display: flex; gap: 8px; flex-wrap: wrap; align-items: end; }
    button { min-height: 40px; padding: 8px 14px; border: none; border-radius: 8px; background: #1f5eff; color: #fff; cursor: pointer; }
    button.secondary { background: #eef2f7; color: #1a1a1a; }
    button.danger { background: #d93025; }
    .table { width: 100%; border-collapse: collapse; }
    th, td { padding: 10px 8px; border-bottom: 1px solid #eef0f3; text-align: left; font-size: 14px; }
    .empty { margin: 0; color: #666; }
    .feedback { margin: 0; padding: 10px 12px; border-radius: 8px; }
    .feedback--success { background: #e8f5e9; color: #1e7a3a; }
    .feedback--error { background: #fdecea; color: #b42318; }
    tr.selected td { background: #f3f7ff; }
  `]
})
export class ProgramListComponent {
  private readonly http = inject(HttpClient);
  private readonly roleService = inject(RoleService);

  etablissementId = '';
  programs: ProgramRow[] = [];
  levels: LevelRow[] = [];
  selectedProgram: ProgramRow | null = null;
  loaded = false;
  levelsLoaded = false;
  successMessage = '';
  errorMessage = '';

  editingProgramId: string | null = null;
  programForm = { code: '', nom: '', actif: true };

  editingLevelId: string | null = null;
  levelForm = { libelle: '', ordre: 1, actif: true };

  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }

  loadPrograms() {
    this.clearMessages();
    if (!this.etablissementId.trim()) { this.programs = []; this.loaded = false; return; }
    this.http.get<ProgramRow[]>(`/api/programs?etablissementId=${encodeURIComponent(this.etablissementId.trim())}`)
      .subscribe({
        next: r => { this.programs = r; this.loaded = true; this.levels = []; this.selectedProgram = null; },
        error: () => { this.errorMessage = 'Impossible de charger les programmes.'; this.loaded = true; }
      });
  }

  saveProgram() {
    this.clearMessages();
    if (!this.etablissementId.trim() && !this.editingProgramId) { this.errorMessage = "L'établissement est obligatoire."; return; }
    if (this.editingProgramId) {
      this.http.put(`/api/programs/${this.editingProgramId}`, {
        code: this.programForm.code, nom: this.programForm.nom,
        etablissementId: this.selectedProgram?.etablissementId ?? this.etablissementId.trim(),
        actif: this.programForm.actif
      }).subscribe({
        next: () => { this.successMessage = 'Programme modifié.'; this.cancelProgramEdit(); this.loadPrograms(); },
        error: (e) => this.errorMessage = this.messageFrom(e, 'La modification du programme a échoué.')
      });
      return;
    }
    this.http.post(`/api/programs`, { code: this.programForm.code, nom: this.programForm.nom, etablissementId: this.etablissementId.trim() })
      .subscribe({
        next: () => { this.successMessage = 'Programme créé.'; this.programForm = { code: '', nom: '', actif: true }; this.loadPrograms(); },
        error: (e) => this.errorMessage = this.messageFrom(e, 'La création du programme a échoué.')
      });
  }

  startEditProgram(p: ProgramRow) { this.editingProgramId = p.id; this.programForm = { code: p.code, nom: p.nom, actif: p.actif }; this.selectedProgram = p; this.clearMessages(); }
  cancelProgramEdit() { this.editingProgramId = null; this.programForm = { code: '', nom: '', actif: true }; }

  deleteProgram(p: ProgramRow) {
    this.clearMessages();
    if (!confirm(`Supprimer le programme "${p.code}" ?`)) return;
    this.http.delete(`/api/programs/${p.id}`).subscribe({
      next: () => { this.successMessage = 'Programme supprimé.'; if (this.selectedProgram?.id === p.id) { this.selectedProgram = null; this.levels = []; } this.loadPrograms(); },
      error: (e) => this.errorMessage = this.messageFrom(e, 'La suppression du programme a échoué.')
    });
  }

  selectProgram(p: ProgramRow) { this.selectedProgram = p; this.cancelLevelEdit(); this.loadLevels(); }

  loadLevels() {
    if (!this.selectedProgram) return;
    this.levelsLoaded = false;
    this.http.get<LevelRow[]>(`/api/programs/${this.selectedProgram.id}/levels`).subscribe({
      next: r => { this.levels = r; this.levelsLoaded = true; },
      error: () => { this.errorMessage = 'Impossible de charger les niveaux.'; this.levelsLoaded = true; }
    });
  }

  saveLevel() {
    if (!this.selectedProgram) return;
    this.clearMessages();
    if (this.editingLevelId) {
      this.http.put(`/api/programs/${this.selectedProgram.id}/levels/${this.editingLevelId}`, {
        libelle: this.levelForm.libelle, ordre: Number(this.levelForm.ordre), actif: this.levelForm.actif
      }).subscribe({
        next: () => { this.successMessage = 'Niveau modifié.'; this.cancelLevelEdit(); this.loadLevels(); },
        error: (e) => this.errorMessage = this.messageFrom(e, 'La modification du niveau a échoué.')
      });
      return;
    }
    this.http.post(`/api/programs/${this.selectedProgram.id}/levels`, { libelle: this.levelForm.libelle, ordre: Number(this.levelForm.ordre) })
      .subscribe({
        next: () => { this.successMessage = 'Niveau ajouté.'; this.levelForm = { libelle: '', ordre: 1, actif: true }; this.loadLevels(); },
        error: (e) => this.errorMessage = this.messageFrom(e, "L'ajout du niveau a échoué.")
      });
  }

  startEditLevel(l: LevelRow) { this.editingLevelId = l.id; this.levelForm = { libelle: l.libelle, ordre: l.ordre, actif: l.actif }; this.clearMessages(); }
  cancelLevelEdit() { this.editingLevelId = null; this.levelForm = { libelle: '', ordre: 1, actif: true }; }

  deleteLevel(l: LevelRow) {
    if (!this.selectedProgram) return;
    this.clearMessages();
    if (!confirm(`Supprimer le niveau "${l.libelle}" (ordre ${l.ordre}) ?`)) return;
    this.http.delete(`/api/programs/${this.selectedProgram.id}/levels/${l.id}`).subscribe({
      next: () => { this.successMessage = 'Niveau supprimé.'; this.loadLevels(); },
      error: (e) => {
        if (e?.status === 409) { this.errorMessage = 'Suppression impossible : ce niveau est utilisé par une classe.'; return; }
        this.errorMessage = this.messageFrom(e, 'La suppression du niveau a échoué.');
      }
    });
  }

  private clearMessages() { this.successMessage = ''; this.errorMessage = ''; }
  private messageFrom(e: any, fallback: string): string { return e?.error?.detail || e?.error?.message || fallback; }
}

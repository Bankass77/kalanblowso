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

interface ProgramRow { id: string; code: string; nom: string; etablissementId: string; actif: boolean; }
interface LevelRow { id: string; programId: string; libelle: string; ordre: number; actif: boolean; }

@Component({
  selector: 'app-program-list',
  standalone: true,
  imports: [CommonModule, FormsModule, TableModule, ButtonModule, InputTextModule, CheckboxModule, TagModule, SelectModule],
  templateUrl: './program-list.component.html',
  styleUrl: './program-list.component.scss'
})
export class ProgramListComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly roleService = inject(RoleService);
  private readonly establishmentService = inject(EstablishmentService);

  etablissementId = '';
  establishments: EstablishmentView[] = [];
  establishmentsLoaded = false;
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
  get establishmentOptions() { return this.establishments.map(e => ({ id: e.id, label: e.code ? `${e.nom} (${e.code})` : e.nom })); }

  ngOnInit() { this.loadEstablishments(); }

  private loadEstablishments() {
    this.establishmentService.list().subscribe({
      next: list => {
        this.establishments = list;
        this.establishmentsLoaded = true;
        if (!this.etablissementId && list.length === 1) {
          this.etablissementId = list[0].id;
          this.loadPrograms();
        }
      },
      error: () => { this.establishmentsLoaded = true; this.errorMessage = "Impossible de charger les établissements."; }
    });
  }

  loadPrograms() {
    this.clearMessages();
    if (!this.etablissementId.trim()) { this.programs = []; this.loaded = false; return; }
    this.http.get<ProgramRow[]>(`/bff/api/programs?etablissementId=${encodeURIComponent(this.etablissementId.trim())}`)
      .subscribe({
        next: r => { this.programs = r; this.loaded = true; this.levels = []; this.selectedProgram = null; },
        error: () => { this.errorMessage = 'Impossible de charger les programmes.'; this.loaded = true; }
      });
  }

  saveProgram() {
    this.clearMessages();
    if (!this.etablissementId.trim() && !this.editingProgramId) { this.errorMessage = "L'établissement est obligatoire."; return; }
    if (this.editingProgramId) {
      this.http.put(`/bff/api/programs/${this.editingProgramId}`, {
        code: this.programForm.code, nom: this.programForm.nom,
        etablissementId: this.selectedProgram?.etablissementId ?? this.etablissementId.trim(),
        actif: this.programForm.actif
      }).subscribe({
        next: () => { this.successMessage = 'Programme modifié.'; this.cancelProgramEdit(); this.loadPrograms(); },
        error: (e) => this.errorMessage = this.messageFrom(e, 'La modification du programme a échoué.')
      });
      return;
    }
    this.http.post(`/bff/api/programs`, { code: this.programForm.code, nom: this.programForm.nom, etablissementId: this.etablissementId.trim() })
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
    this.http.delete(`/bff/api/programs/${p.id}`).subscribe({
      next: () => { this.successMessage = 'Programme supprimé.'; if (this.selectedProgram?.id === p.id) { this.selectedProgram = null; this.levels = []; } this.loadPrograms(); },
      error: (e) => this.errorMessage = this.messageFrom(e, 'La suppression du programme a échoué.')
    });
  }

  selectProgram(p: ProgramRow) { this.selectedProgram = p; this.cancelLevelEdit(); this.loadLevels(); }

  loadLevels() {
    if (!this.selectedProgram) return;
    this.levelsLoaded = false;
    this.http.get<LevelRow[]>(`/bff/api/programs/${this.selectedProgram.id}/levels`).subscribe({
      next: r => { this.levels = r; this.levelsLoaded = true; },
      error: () => { this.errorMessage = 'Impossible de charger les niveaux.'; this.levelsLoaded = true; }
    });
  }

  saveLevel() {
    if (!this.selectedProgram) return;
    this.clearMessages();
    if (this.editingLevelId) {
      this.http.put(`/bff/api/programs/${this.selectedProgram.id}/levels/${this.editingLevelId}`, {
        libelle: this.levelForm.libelle, ordre: Number(this.levelForm.ordre), actif: this.levelForm.actif
      }).subscribe({
        next: () => { this.successMessage = 'Niveau modifié.'; this.cancelLevelEdit(); this.loadLevels(); },
        error: (e) => this.errorMessage = this.messageFrom(e, 'La modification du niveau a échoué.')
      });
      return;
    }
    this.http.post(`/bff/api/programs/${this.selectedProgram.id}/levels`, { libelle: this.levelForm.libelle, ordre: Number(this.levelForm.ordre) })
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
    this.http.delete(`/bff/api/programs/${this.selectedProgram.id}/levels/${l.id}`).subscribe({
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

import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RoleService } from '../../core/role.service';

interface Row { [k: string]: string; }

@Component({
  selector: 'app-placeholder-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>{{ title }}</h2>
        <p class="muted">Données de démonstration pour test. Vous pouvez ajouter une ligne.</p>
      </div>

      <div class="card" *ngIf="canEdit">
        <h3>Ajouter</h3>
        <div class="grid">
          <label *ngFor="let c of columns">{{ c }}
            <input [(ngModel)]="draft[c]" [name]="c" />
          </label>
        </div>
        <div class="actions"><button type="button" (click)="add()">Enregistrer</button></div>
        <p class="ok" *ngIf="message">{{ message }}</p>
      </div>

      <div class="card">
        <table class="table">
          <thead><tr><th *ngFor="let c of columns">{{ c }}</th></tr></thead>
          <tbody>
            <tr *ngFor="let row of rows">
              <td *ngFor="let c of columns">{{ row[c] }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} .page__header h2,h3{margin:0;color:#1f5eff} .muted{margin:6px 0 0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;overflow:auto;display:grid;gap:12px}
    .grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:12px}
    label{display:grid;gap:6px;font-size:14px;font-weight:600}
    input{padding:10px;border:1px solid #cfd7e3;border-radius:8px}
    button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;width:fit-content}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
    th{color:#333} .ok{margin:0;color:#1e7a3a}
  `]
})
export class PlaceholderPage {
  private readonly route = inject(ActivatedRoute);
  private readonly roleService = inject(RoleService);
  title = this.route.snapshot.data['title'] ?? 'Section';
  columns: string[] = [];
  rows: Row[] = [];
  draft: Row = {};
  message = '';

  get canEdit(): boolean {
    const r = this.roleService.currentRole;
    if (!r) return false;
    const adminOnly = ['Inscriptions', 'Emplois du temps', 'Agenda et cantine'];
    const teacherManage = ['Cahier de textes', 'Compétences'];
    if (adminOnly.includes(this.title)) return r === 'ADMIN';
    if (teacherManage.includes(this.title)) return r === 'ADMIN' || r === 'ENSEIGNANT';
    if (this.title === 'Communication') return ['ADMIN', 'VIE_SCOLAIRE', 'ENSEIGNANT', 'PARENT', 'ELEVE'].includes(r); // CR tous
    // Résultats / Mes données / Stage : consultation seule
    return false;
  }

  constructor() {
    const data = this.dataFor(this.title);
    this.columns = data.columns;
    this.rows = data.rows;
    this.columns.forEach(c => this.draft[c] = '');
  }

  add() {
    const row: Row = {};
    let hasValue = false;
    this.columns.forEach(c => { row[c] = this.draft[c] || ''; if (row[c]) hasValue = true; });
    if (!hasValue) return;
    this.rows = [row, ...this.rows];
    this.columns.forEach(c => this.draft[c] = '');
    this.message = 'Enregistré (démo).';
  }

  private dataFor(title: string): { columns: string[]; rows: Row[] } {
    const map: Record<string, { columns: string[]; rows: Row[] }> = {
      'Inscriptions': { columns: ['Élève', 'Classe', 'Année', 'Statut'], rows: [
        { 'Élève': 'Fanny PARENT', 'Classe': '3A', 'Année': '2026-2027', 'Statut': 'Validée' },
        { 'Élève': 'Moussa TRAORE', 'Classe': '3B', 'Année': '2026-2027', 'Statut': 'En attente' },
      ]},
      'Emplois du temps': { columns: ['Classe', 'Jour', 'Heure', 'Matière', 'Salle'], rows: [
        { 'Classe': '3A', 'Jour': 'Lundi', 'Heure': '08:00 - 10:00', 'Matière': 'Mathématiques', 'Salle': 'S1' },
        { 'Classe': '3A', 'Jour': 'Lundi', 'Heure': '10:15 - 12:15', 'Matière': 'Français', 'Salle': 'S2' },
      ]},
      'Agenda et cantine': { columns: ['Date', 'Type', 'Titre', 'Statut'], rows: [
        { 'Date': '2026-09-20', 'Type': 'Événement', 'Titre': 'Réunion parents-professeurs', 'Statut': 'Publié' },
        { 'Date': '2026-09-21', 'Type': 'Cantine', 'Titre': 'Riz sauce arachide', 'Statut': 'Publié' },
      ]},
      'Cahier de textes': { columns: ['Matière', 'Contenu', 'Échéance', 'Statut'], rows: [
        { 'Matière': 'Mathématiques', 'Contenu': 'Exercices page 42 n°1 à 5', 'Échéance': '2026-09-22', 'Statut': 'À faire' },
        { 'Matière': 'Français', 'Contenu': 'Lire le chapitre 3', 'Échéance': '2026-09-23', 'Statut': 'À faire' },
      ]},
      'Compétences': { columns: ['Matière', 'Compétence', 'Niveau'], rows: [
        { 'Matière': 'Mathématiques', 'Compétence': 'Résoudre des équations simples', 'Niveau': 'Acquis' },
        { 'Matière': 'Français', 'Compétence': 'Rédiger un texte argumentatif', 'Niveau': 'En cours' },
      ]},
      'Résultats': { columns: ['Période', 'Moyenne', 'Rang', 'Appréciation'], rows: [
        { 'Période': 'Trimestre 1', 'Moyenne': '13,50/20', 'Rang': '5e / 32', 'Appréciation': 'Bon travail' },
      ]},
      'Mes données': { columns: ['Champ', 'Valeur'], rows: [
        { 'Champ': 'Nom', 'Valeur': 'PARENT Fanny' },
        { 'Champ': 'Matricule', 'Valeur': 'ELEV-2026-001' },
        { 'Champ': 'Classe', 'Valeur': '3A' },
      ]},
      'Stage': { columns: ['Entreprise', 'Période', 'Tuteur', 'Statut'], rows: [
        { 'Entreprise': 'Kalan Tech', 'Période': '2027-03-01 au 2027-03-15', 'Tuteur': 'M. Diallo', 'Statut': 'À confirmer' },
      ]},
      'Communication': { columns: ['Date', 'De', 'Objet', 'Statut'], rows: [
        { 'Date': '2026-09-15', 'De': 'Administration', 'Objet': 'Réunion parents-professeurs', 'Statut': 'Non lu' },
        { 'Date': '2026-09-14', 'De': 'Prof. Mathématiques', 'Objet': 'Devoir à rendre', 'Statut': 'Lu' },
      ]},
    };
    return map[title] ?? { columns: ['Information', 'Valeur'], rows: [{ 'Information': title, 'Valeur': 'Donnée de démonstration.' }] };
  }
}

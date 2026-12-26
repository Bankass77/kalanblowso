import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RoleService } from '../../core/role.service';

interface Row { [k: string]: string; }
interface Field { key: string; label: string; type: 'text' | 'date' | 'select'; placeholder?: string; options?: string[]; required?: boolean; pattern?: string; }

@Component({
  selector: 'app-placeholder-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>{{ title }}</h2>
        <p class="muted">Données de démonstration pour test.</p>
      </div>

      <div class="card" *ngIf="canEdit">
        <h3>Ajouter</h3>
        <form class="grid" (ngSubmit)="add()" #f="ngForm">
          <label *ngFor="let field of fields">{{ field.label }}
            <select *ngIf="field.type==='select'" [(ngModel)]="draft[field.key]" [name]="field.key" [required]="!!field.required">
              <option value="">Sélectionner...</option>
              <option *ngFor="let opt of field.options" [value]="opt">{{ opt }}</option>
            </select>
            <input *ngIf="field.type!=='select'" [(ngModel)]="draft[field.key]" [name]="field.key"
                   [type]="field.type" [placeholder]="field.placeholder || ''"
                   [required]="!!field.required" [attr.pattern]="field.pattern || null" />
          </label>
          <div class="actions full">
            <button type="submit" [disabled]="f.invalid">Enregistrer</button>
            <span class="error" *ngIf="error">{{ error }}</span>
            <span class="ok" *ngIf="message">{{ message }}</span>
          </div>
        </form>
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
    input,select{padding:10px;border:1px solid #cfd7e3;border-radius:8px;min-height:40px}
    button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;width:fit-content}
    button[disabled]{opacity:.5;cursor:not-allowed}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
    th{color:#333} .ok{color:#1e7a3a;font-size:14px} .error{color:#b42318;font-size:14px}
    .actions{display:flex;gap:12px;align-items:center;flex-wrap:wrap} .full{grid-column:1/-1}
  `]
})
export class PlaceholderPage {
  private readonly route = inject(ActivatedRoute);
  private readonly roleService = inject(RoleService);
  title = this.route.snapshot.data['title'] ?? 'Section';
  fields: Field[] = [];
  columns: string[] = [];
  rows: Row[] = [];
  draft: Row = {};
  message = '';
  error = '';

  get canEdit(): boolean {
    const r = this.roleService.currentRole;
    if (!r) return false;
    const adminOnly = ['Inscriptions', 'Emplois du temps', 'Agenda et cantine'];
    const teacherManage = ['Cahier de textes', 'Compétences'];
    if (adminOnly.includes(this.title)) return r === 'ADMIN';
    if (teacherManage.includes(this.title)) return r === 'ADMIN' || r === 'ENSEIGNANT';
    if (this.title === 'Communication') return ['ADMIN', 'VIE_SCOLAIRE', 'ENSEIGNANT', 'PARENT', 'ELEVE'].includes(r);
    return false;
  }

  constructor() {
    const data = this.dataFor(this.title);
    this.fields = data.fields;
    this.columns = data.fields.map(f => f.label);
    this.rows = data.rows;
    this.fields.forEach(f => this.draft[f.key] = '');
  }

  add() {
    this.message = ''; this.error = '';
    const row: Row = {};
    for (const f of this.fields) {
      const value = (this.draft[f.key] || '').trim();
      if (f.required && !value) { this.error = `Le champ "${f.label}" est obligatoire.`; return; }
      if (value && f.pattern && !new RegExp(f.pattern).test(value)) { this.error = `Format invalide pour "${f.label}".`; return; }
      row[f.label] = value;
    }
    this.rows = [row, ...this.rows];
    this.fields.forEach(f => this.draft[f.key] = '');
    this.message = 'Enregistré (démo).';
  }

  private dataFor(title: string): { fields: Field[]; rows: Row[] } {
    const map: Record<string, { fields: Field[]; rows: Row[] }> = {
      'Inscriptions': { fields: [
        { key: 'eleve', label: 'Élève', type: 'text', placeholder: 'Nom Prénom', required: true },
        { key: 'classe', label: 'Classe', type: 'select', required: true, options: ['3A', '3B', '4A', '5A', '6A'] },
        { key: 'annee', label: 'Année', type: 'text', placeholder: '2026-2027', required: true, pattern: '^\\d{4}-\\d{4}$' },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['En attente', 'Validée', 'Clôturée', 'Transférée'] },
      ], rows: [
        { 'Élève': 'Fanny PARENT', 'Classe': '3A', 'Année': '2026-2027', 'Statut': 'Validée' },
        { 'Élève': 'Moussa TRAORE', 'Classe': '3B', 'Année': '2026-2027', 'Statut': 'En attente' },
      ]},
      'Emplois du temps': { fields: [
        { key: 'classe', label: 'Classe', type: 'select', required: true, options: ['3A', '3B', '4A'] },
        { key: 'jour', label: 'Jour', type: 'select', required: true, options: ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi'] },
        { key: 'heure', label: 'Heure', type: 'text', placeholder: '08:00 - 10:00', required: true, pattern: '^\\d{2}:\\d{2}\\s*-\\s*\\d{2}:\\d{2}$' },
        { key: 'matiere', label: 'Matière', type: 'text', placeholder: 'Mathématiques', required: true },
        { key: 'salle', label: 'Salle', type: 'text', placeholder: 'S1', required: true },
      ], rows: [
        { 'Classe': '3A', 'Jour': 'Lundi', 'Heure': '08:00 - 10:00', 'Matière': 'Mathématiques', 'Salle': 'S1' },
        { 'Classe': '3A', 'Jour': 'Lundi', 'Heure': '10:15 - 12:15', 'Matière': 'Français', 'Salle': 'S2' },
      ]},
      'Agenda et cantine': { fields: [
        { key: 'date', label: 'Date', type: 'date', required: true },
        { key: 'type', label: 'Type', type: 'select', required: true, options: ['Événement', 'Cantine', 'Information', 'Sondage'] },
        { key: 'titre', label: 'Titre', type: 'text', placeholder: 'Titre', required: true },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['Brouillon', 'Publié'] },
      ], rows: [
        { 'Date': '2026-09-20', 'Type': 'Événement', 'Titre': 'Réunion parents-professeurs', 'Statut': 'Publié' },
        { 'Date': '2026-09-21', 'Type': 'Cantine', 'Titre': 'Riz sauce arachide', 'Statut': 'Publié' },
      ]},
      'Cahier de textes': { fields: [
        { key: 'matiere', label: 'Matière', type: 'text', placeholder: 'Mathématiques', required: true },
        { key: 'contenu', label: 'Contenu', type: 'text', placeholder: 'Exercices page 42 n°1 à 5', required: true },
        { key: 'echeance', label: 'Échéance', type: 'date', required: true },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['À faire', 'Fait'] },
      ], rows: [
        { 'Matière': 'Mathématiques', 'Contenu': 'Exercices page 42 n°1 à 5', 'Échéance': '2026-09-22', 'Statut': 'À faire' },
        { 'Matière': 'Français', 'Contenu': 'Lire le chapitre 3', 'Échéance': '2026-09-23', 'Statut': 'À faire' },
      ]},
      'Compétences': { fields: [
        { key: 'matiere', label: 'Matière', type: 'text', placeholder: 'Mathématiques', required: true },
        { key: 'competence', label: 'Compétence', type: 'text', placeholder: 'Résoudre des équations simples', required: true },
        { key: 'niveau', label: 'Niveau', type: 'select', required: true, options: ['Non évalué', 'En cours', 'Acquis', 'Dépassé'] },
      ], rows: [
        { 'Matière': 'Mathématiques', 'Compétence': 'Résoudre des équations simples', 'Niveau': 'Acquis' },
        { 'Matière': 'Français', 'Compétence': 'Rédiger un texte argumentatif', 'Niveau': 'En cours' },
      ]},
      'Résultats': { fields: [
        { key: 'periode', label: 'Période', type: 'text', placeholder: 'Trimestre 1', required: true },
        { key: 'moyenne', label: 'Moyenne', type: 'text', placeholder: '13,50/20', required: true },
        { key: 'rang', label: 'Rang', type: 'text', placeholder: '5e / 32', required: true },
        { key: 'appreciation', label: 'Appréciation', type: 'text', placeholder: 'Bon travail', required: true },
      ], rows: [
        { 'Période': 'Trimestre 1', 'Moyenne': '13,50/20', 'Rang': '5e / 32', 'Appréciation': 'Bon travail' },
      ]},
      'Mes données': { fields: [
        { key: 'champ', label: 'Champ', type: 'text', required: true },
        { key: 'valeur', label: 'Valeur', type: 'text', required: true },
      ], rows: [
        { 'Champ': 'Nom', 'Valeur': 'PARENT Fanny' },
        { 'Champ': 'Matricule', 'Valeur': 'ELEV-2026-001' },
        { 'Champ': 'Classe', 'Valeur': '3A' },
      ]},
      'Stage': { fields: [
        { key: 'entreprise', label: 'Entreprise', type: 'text', placeholder: 'Nom entreprise', required: true },
        { key: 'periode', label: 'Période', type: 'text', placeholder: '2027-03-01 au 2027-03-15', required: true },
        { key: 'tuteur', label: 'Tuteur', type: 'text', placeholder: 'Nom tuteur', required: true },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['À confirmer', 'En cours', 'Terminé'] },
      ], rows: [
        { 'Entreprise': 'Kalan Tech', 'Période': '2027-03-01 au 2027-03-15', 'Tuteur': 'M. Diallo', 'Statut': 'À confirmer' },
      ]},
      'Communication': { fields: [
        { key: 'date', label: 'Date', type: 'date', required: true },
        { key: 'de', label: 'De', type: 'text', placeholder: 'Votre nom / rôle', required: true },
        { key: 'objet', label: 'Objet', type: 'text', placeholder: 'Objet du message', required: true },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['Non lu', 'Lu'] },
      ], rows: [
        { 'Date': '2026-09-15', 'De': 'Administration', 'Objet': 'Réunion parents-professeurs', 'Statut': 'Non lu' },
        { 'Date': '2026-09-14', 'De': 'Prof. Mathématiques', 'Objet': 'Devoir à rendre', 'Statut': 'Lu' },
      ]},
    };
    return map[title] ?? { fields: [{ key: 'info', label: 'Information', type: 'text', required: true }, { key: 'valeur', label: 'Valeur', type: 'text', required: true }], rows: [{ 'Information': title, 'Valeur': 'Donnée de démonstration.' }] };
  }
}

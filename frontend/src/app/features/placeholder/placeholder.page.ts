import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';

interface Row { [k: string]: string; }

@Component({
  selector: 'app-placeholder-page',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>{{ title }}</h2>
        <p class="muted">Données de démonstration pour test.</p>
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
    .page{display:grid;gap:16px} .page__header h2{margin:0;color:#1f5eff} .muted{margin:6px 0 0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;overflow:auto}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
    th{color:#333}
  `]
})
export class PlaceholderPage {
  private readonly route = inject(ActivatedRoute);
  title = this.route.snapshot.data['title'] ?? 'Section';
  columns: string[] = [];
  rows: Row[] = [];

  constructor() {
    const data = this.dataFor(this.title);
    this.columns = data.columns;
    this.rows = data.rows;
  }

  private dataFor(title: string): { columns: string[]; rows: Row[] } {
    const map: Record<string, { columns: string[]; rows: Row[] }> = {
      'Inscriptions': {
        columns: ['Élève', 'Classe', 'Année', 'Statut'],
        rows: [
          { 'Élève': 'Fanny PARENT', 'Classe': '3A', 'Année': '2026-2027', 'Statut': 'Validée' },
          { 'Élève': 'Moussa TRAORE', 'Classe': '3B', 'Année': '2026-2027', 'Statut': 'En attente' },
          { 'Élève': 'Awa DEMBELE', 'Classe': '3A', 'Année': '2026-2027', 'Statut': 'En attente' },
        ]
      },
      'Emplois du temps': {
        columns: ['Classe', 'Jour', 'Heure', 'Matière', 'Salle'],
        rows: [
          { 'Classe': '3A', 'Jour': 'Lundi', 'Heure': '08:00 - 10:00', 'Matière': 'Mathématiques', 'Salle': 'S1' },
          { 'Classe': '3A', 'Jour': 'Lundi', 'Heure': '10:15 - 12:15', 'Matière': 'Français', 'Salle': 'S2' },
          { 'Classe': '3B', 'Jour': 'Mardi', 'Heure': '08:00 - 10:00', 'Matière': 'Anglais', 'Salle': 'S3' },
        ]
      },
      'Agenda et cantine': {
        columns: ['Date', 'Type', 'Titre', 'Statut'],
        rows: [
          { 'Date': '2026-09-20', 'Type': 'Événement', 'Titre': 'Réunion parents-professeurs', 'Statut': 'Publié' },
          { 'Date': '2026-09-21', 'Type': 'Cantine', 'Titre': 'Riz sauce arachide', 'Statut': 'Publié' },
          { 'Date': '2026-09-25', 'Type': 'Information', 'Titre': 'Sortie pédagogique 3A', 'Statut': 'Brouillon' },
        ]
      },
      'Cahier de textes': {
        columns: ['Matière', 'Contenu', 'Échéance', 'Statut'],
        rows: [
          { 'Matière': 'Mathématiques', 'Contenu': 'Exercices page 42 n°1 à 5', 'Échéance': '2026-09-22', 'Statut': 'À faire' },
          { 'Matière': 'Français', 'Contenu': 'Lire le chapitre 3', 'Échéance': '2026-09-23', 'Statut': 'À faire' },
          { 'Matière': 'Anglais', 'Contenu': 'Réviser Unit 1', 'Échéance': '2026-09-24', 'Statut': 'Fait' },
        ]
      },
      'Compétences': {
        columns: ['Matière', 'Compétence', 'Niveau'],
        rows: [
          { 'Matière': 'Mathématiques', 'Compétence': 'Résoudre des équations simples', 'Niveau': 'Acquis' },
          { 'Matière': 'Français', 'Compétence': 'Rédiger un texte argumentatif', 'Niveau': 'En cours' },
          { 'Matière': 'Anglais', 'Compétence': 'Comprendre un dialogue simple', 'Niveau': 'Acquis' },
        ]
      },
      'Résultats': {
        columns: ['Période', 'Moyenne', 'Rang', 'Appréciation'],
        rows: [
          { 'Période': 'Trimestre 1', 'Moyenne': '13,50/20', 'Rang': '5e / 32', 'Appréciation': 'Bon travail' },
          { 'Période': 'Trimestre 2', 'Moyenne': '14,10/20', 'Rang': '4e / 32', 'Appréciation': 'Progression' },
        ]
      },
      'Mes données': {
        columns: ['Champ', 'Valeur'],
        rows: [
          { 'Champ': 'Nom', 'Valeur': 'PARENT Fanny' },
          { 'Champ': 'Matricule', 'Valeur': 'ELEV-2026-001' },
          { 'Champ': 'Classe', 'Valeur': '3A' },
          { 'Champ': 'Année scolaire', 'Valeur': '2026-2027' },
        ]
      },
      'Stage': {
        columns: ['Entreprise', 'Période', 'Tuteur', 'Statut'],
        rows: [
          { 'Entreprise': 'Kalan Tech', 'Période': '2027-03-01 au 2027-03-15', 'Tuteur': 'M. Diallo', 'Statut': 'À confirmer' },
        ]
      },
      'Communication': {
        columns: ['Date', 'De', 'Objet', 'Statut'],
        rows: [
          { 'Date': '2026-09-15', 'De': 'Administration', 'Objet': 'Réunion parents-professeurs', 'Statut': 'Non lu' },
          { 'Date': '2026-09-14', 'De': 'Prof. Mathématiques', 'Objet': 'Devoir à rendre', 'Statut': 'Lu' },
          { 'Date': '2026-09-12', 'De': 'Vie scolaire', 'Objet': 'Rappel règlement', 'Statut': 'Lu' },
        ]
      },
    };

    return map[title] ?? {
      columns: ['Information', 'Valeur'],
      rows: [{ 'Information': title, 'Valeur': 'Aucune donnée de démonstration.' }]
    };
  }
}

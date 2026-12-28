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
  templateUrl: './placeholder.page.html',
  styleUrl: './placeholder.page.scss'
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
    this.message = 'Enregistré.';
  }

  private dataFor(title: string): { fields: Field[]; rows: Row[] } {
    const map: Record<string, { fields: Field[]; rows: Row[] }> = {
      'Inscriptions': { fields: [
        { key: 'eleve', label: 'Élève', type: 'text', placeholder: 'Nom Prénom', required: true },
        { key: 'classe', label: 'Classe', type: 'select', required: true, options: ['3A', '3B', '4A', '5A', '6A'] },
        { key: 'annee', label: 'Année', type: 'text', placeholder: '2026-2027', required: true, pattern: '^\\d{4}-\\d{4}$' },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['En attente', 'Validée', 'Clôturée', 'Transférée'] },
      ], rows: []},
      'Emplois du temps': { fields: [
        { key: 'classe', label: 'Classe', type: 'select', required: true, options: ['3A', '3B', '4A'] },
        { key: 'jour', label: 'Jour', type: 'select', required: true, options: ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi'] },
        { key: 'heure', label: 'Heure', type: 'text', placeholder: '08:00 - 10:00', required: true, pattern: '^\\d{2}:\\d{2}\\s*-\\s*\\d{2}:\\d{2}$' },
        { key: 'matiere', label: 'Matière', type: 'text', placeholder: 'Mathématiques', required: true },
        { key: 'salle', label: 'Salle', type: 'text', placeholder: 'S1', required: true },
      ], rows: []},
      'Agenda et cantine': { fields: [
        { key: 'date', label: 'Date', type: 'date', required: true },
        { key: 'type', label: 'Type', type: 'select', required: true, options: ['Événement', 'Cantine', 'Information', 'Sondage'] },
        { key: 'titre', label: 'Titre', type: 'text', placeholder: 'Titre', required: true },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['Brouillon', 'Publié'] },
      ], rows: []},
      'Cahier de textes': { fields: [
        { key: 'matiere', label: 'Matière', type: 'text', placeholder: 'Mathématiques', required: true },
        { key: 'contenu', label: 'Contenu', type: 'text', placeholder: 'Exercices page 42 n°1 à 5', required: true },
        { key: 'echeance', label: 'Échéance', type: 'date', required: true },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['À faire', 'Fait'] },
      ], rows: []},
      'Compétences': { fields: [
        { key: 'matiere', label: 'Matière', type: 'text', placeholder: 'Mathématiques', required: true },
        { key: 'competence', label: 'Compétence', type: 'text', placeholder: 'Résoudre des équations simples', required: true },
        { key: 'niveau', label: 'Niveau', type: 'select', required: true, options: ['Non évalué', 'En cours', 'Acquis', 'Dépassé'] },
      ], rows: []},
      'Résultats': { fields: [
        { key: 'periode', label: 'Période', type: 'text', placeholder: 'Trimestre 1', required: true },
        { key: 'moyenne', label: 'Moyenne', type: 'text', placeholder: '13,50/20', required: true },
        { key: 'rang', label: 'Rang', type: 'text', placeholder: '5e / 32', required: true },
        { key: 'appreciation', label: 'Appréciation', type: 'text', placeholder: 'Bon travail', required: true },
      ], rows: []},
      'Mes données': { fields: [
        { key: 'champ', label: 'Champ', type: 'text', required: true },
        { key: 'valeur', label: 'Valeur', type: 'text', required: true },
      ], rows: []},
      'Stage': { fields: [
        { key: 'entreprise', label: 'Entreprise', type: 'text', placeholder: 'Nom entreprise', required: true },
        { key: 'periode', label: 'Période', type: 'text', placeholder: '2027-03-01 au 2027-03-15', required: true },
        { key: 'tuteur', label: 'Tuteur', type: 'text', placeholder: 'Nom tuteur', required: true },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['À confirmer', 'En cours', 'Terminé'] },
      ], rows: []},
      'Communication': { fields: [
        { key: 'date', label: 'Date', type: 'date', required: true },
        { key: 'de', label: 'De', type: 'text', placeholder: 'Votre nom / rôle', required: true },
        { key: 'objet', label: 'Objet', type: 'text', placeholder: 'Objet du message', required: true },
        { key: 'statut', label: 'Statut', type: 'select', required: true, options: ['Non lu', 'Lu'] },
      ], rows: []},
    };
    return map[title] ?? { fields: [{ key: 'info', label: 'Information', type: 'text', required: true }, { key: 'valeur', label: 'Valeur', type: 'text', required: true }], rows: [] };
  }
}

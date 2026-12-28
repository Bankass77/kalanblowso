import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { DashboardCardComponent } from '../../shared/dashboard-card.component';
import { TimetableCardComponent } from '../timetable/timetable-card.component';
import { LearnerContextService } from '../../core/learner-context.service';
import { RoleService } from '../../core/role.service';
import { CardConfig } from '../../core/role-config';

const CARD_ROUTE: Record<string, string> = {
  'Absences des élèves': '/absences',
  'Absences et punitions': '/absences',
  'Notes': '/grades',
  'Notes et devoirs': '/grades',
  'Utilisateurs': '/users',
  'Classes et matières': '/classes',
  'Mes classes': '/classes',
  'Absences des enseignants': '/teacher-absences',
  'Discussions': '/discussions',
  'Discussions et cantine': '/discussions',
  'Emploi du temps': '/timetables',
  'Mes cours du jour': '/timetables',
  'Emplois du temps': '/timetables',
  'Travail à faire': '/homework',
  'Prochains DS': '/homework',
  'Devoirs et DS': '/homework',
  'Cahier de textes': '/homework',
  'Évaluations': '/competencies',
  'Compétences': '/competencies',
  'Notes à saisir': '/grades',
  'Copies à corriger': '/grades',
  'Agenda et informations': '/agenda',
  'Publications': '/agenda',
  'Agenda et cantine': '/agenda',
  'Comptes à traiter': '/users',
  'Inscriptions': '/enrollments',
  'Appel en cours': '/absences',
};

const CARD_DEMO: Record<string, string[]> = {
  'Emploi du temps': ['08:00 - 10:00 · Mathématiques (S1)', '10:15 - 12:15 · Français (S2)'],
  'Travail à faire': ['Mathématiques : exercices p.42 n°1-5 · pour 22/09 · À faire', 'Français : lire chapitre 3 · pour 23/09 · À faire'],
  'Prochains DS': ['Mathématiques · 25/09 · 08:00', 'Français · 28/09 · 10:00'],
  'Notes': ['Moyenne : 13,50/20', 'Mathématiques : 15/20 · Français : 12/20'],
  'Évaluations': ['Mathématiques : Résoudre des équations — Acquis', 'Français : Rédaction — En cours'],
  'Absences et punitions': ['Absence · 15/09 · Non justifiée', 'Retard · 20/09 · Justifié'],
  'Agenda et informations': ['Réunion parents-professeurs · 20/09', 'Menu cantine : Riz sauce arachide'],
  'Discussions et cantine': ['2 messages non lus', 'Menu du jour : Riz sauce arachide'],
  'Utilisateurs': ['12 élèves, 8 parents, 5 enseignants'],
  'Comptes à traiter': ['1 compte bloqué', '2 mots de passe provisoires'],
  'Classes et matières': ['6 classes · 12 matières'],
  'Inscriptions': ['2 dossiers en attente'],
  'Emplois du temps': ['1 conflit de salle à corriger'],
  'Absences des élèves': ['3 absences aujourd’hui · 1 non justifiée'],
  'Absences des enseignants': ['1 absence à valider · 0 cours sans remplaçant'],
  'Publications': ['1 événement à publier', 'Menu cantine à publier'],
  'Notes et devoirs': ['Moyenne établissement : 12,8/20'],
  'Discussions': ['2 messages non lus'],
  'Mes cours du jour': ['08:00 - 10:00 · 3A Mathématiques (S1)', '10:15 - 12:15 · 3B Mathématiques (S2)'],
  'Appel en cours': ['3A · 28 présents · 1 absent · 1 retard'],
  'Devoirs et DS': ['3A · Contrôle algèbre · 25/09', '3B · Devoir fractions · 26/09'],
  'Copies à corriger': ['3A · 12 copies', '3B · 9 copies'],
  'Notes à saisir': ['3A · DS algèbre · 3 notes manquantes'],
  'Compétences': ['3A · Résoudre des équations — à évaluer'],
};

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [CommonModule, RouterLink, DashboardCardComponent, TimetableCardComponent],
  templateUrl: './home.page.html',
  styleUrl: './home.page.scss'
})

export class HomePage implements OnInit {
  private readonly learnerContext = inject(LearnerContextService);
  private readonly roleService = inject(RoleService);
  private readonly http = inject(HttpClient);
  readonly summary = signal<any>(null);
  readonly viewMode = signal<'day' | 'period'>('day');

  selectedLearnerId = this.learnerContext.selectedLearnerId;

  roleTitle = computed(() => this.roleService.getConfig(this.roleService.currentRole)?.title ?? 'Accueil');
  visibleCards = computed<CardConfig[]>(() => this.roleService.getConfig(this.roleService.currentRole)?.cards ?? []);
  showViewToggle = computed(() => {
    const r = this.roleService.currentRole;
    return r === 'ELEVE' || r === 'PARENT';
  });

  ngOnInit(): void {
    const role = this.roleService.currentRole;
    if (role === 'ADMIN' || role === 'VIE_SCOLAIRE') {
      this.http.get<any>('/bff/api/attendance/summary').subscribe({ next: v => this.summary.set({ ...(this.summary() ?? {}), ...v }), error: () => {} });
    }
    if (role === 'ADMIN') {
      this.http.get<any[]>('/bff/api/1/users').subscribe({ next: users => this.summary.set({ ...(this.summary() ?? {}), users: users.length }), error: () => {} });
    }
    const learnerId = this.selectedLearnerId();
    if ((role === 'ELEVE' || role === 'PARENT') && learnerId && learnerId !== 'null' && learnerId !== 'undefined') {
      this.http.get<any>('/bff/home/summary', { params: { learnerId } }).subscribe({
        next: v => this.summary.set({ ...(this.summary() ?? {}), ...v }),
        error: () => {}
      });
    }
  }

  linesFor(title: string): string[] {
    const s = this.summary();
    if (s) {
      if (title === 'Utilisateurs' && s.users !== undefined) return [`${s.users} utilisateur(s)`, 'Comptes actifs et à gérer'];
      if (title === 'Absences des élèves' && s.studentAbsences !== undefined) return [`${s.studentAbsences} absence(s) déclarée(s)`, 'Voir le détail par élève'];
      if (title === 'Absences des enseignants' && s.teacherAbsences !== undefined) return [`${s.teacherAbsences} absence(s)`, `${s.teacherAbsencesPending ?? 0} à valider`];
      if (title === 'Absences et punitions' && s.absencesCount !== undefined) return [`${s.absencesCount} absence(s) enregistrée(s)`, 'Voir le détail'];
    }
    return CARD_DEMO[title] ?? ['Aucune donnée.'];
  }

  routeFor(title: string): string | null {
    return CARD_ROUTE[title] ?? null;
  }
}

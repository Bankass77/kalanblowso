export interface MenuItem {
  label: string;
  path: string;
  permission?: string;
}

export interface CardConfig {
  title: string;
  description: string;
  action: string;
}

export interface RoleConfig {
  title: string;
  badge: string;
  menu: MenuItem[];
  cards: CardConfig[];
  permissions: string[];
}

export const ROLE_CONFIGS: Record<string, RoleConfig> = {
  ADMIN: {
    title: 'Accueil administrateur',
    badge: 'ADMIN',
    menu: [
      { label: 'Utilisateurs et rôles', path: '/users', permission: 'users:read' },
      { label: 'Classes et matières', path: '/classes', permission: 'classes:read' },
      { label: 'Programmes et niveaux', path: '/programs', permission: 'programs:read' },
      { label: 'Matières et coefficients', path: '/subjects', permission: 'subjects:read' },
      { label: 'Inscriptions', path: '/enrollments', permission: 'enrollments:read' },
      { label: 'Emplois du temps', path: '/timetables', permission: 'timetables:read' },
      { label: 'Vie scolaire', path: '/absences', permission: 'absences:read' },
      { label: 'Agenda et cantine', path: '/agenda', permission: 'agenda:read' },
      { label: 'Notes (lecture)', path: '/grades', permission: 'grades:read' },
      { label: 'Communication', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: [
      { title: 'Utilisateurs', description: "Nombre d'élèves, parents, enseignants", action: 'Gérer les utilisateurs' },
      { title: 'Comptes à traiter', description: 'Comptes bloqués, mots de passe provisoires', action: 'Gérer les comptes' },
      { title: 'Classes et matières', description: 'Nombre de classes et de matières', action: 'Gérer' },
      { title: 'Inscriptions', description: 'Dossiers en attente', action: 'Traiter' },
      { title: 'Emplois du temps', description: 'Conflits de salle, cours sans enseignant', action: 'Corriger' },
      { title: 'Absences des élèves', description: 'Total du jour, non justifiées', action: 'Gérer' },
      { title: 'Absences des enseignants', description: 'À valider, cours sans remplaçant', action: 'Gérer' },
      { title: 'Publications', description: 'Événements, menu à publier', action: 'Publier' },
      { title: 'Notes et devoirs', description: "Moyenne de l'établissement", action: 'Consulter' },
      { title: 'Discussions', description: 'Messages non lus', action: 'Répondre' },
    ],
    permissions: [
      'users:read', 'users:create', 'users:update', 'users:delete',
      'classes:read',
      'programs:read', 'classes:create', 'classes:update', 'classes:delete',
      'programs:read', 'programs:create', 'programs:update', 'programs:delete',
      'subjects:read', 'subjects:create', 'subjects:update', 'subjects:delete',
      'enrollments:read', 'enrollments:create', 'enrollments:update', 'enrollments:delete',
      'timetables:read', 'timetables:create', 'timetables:update', 'timetables:delete',
      'absences:read', 'absences:create', 'absences:update', 'absences:delete',
      'teacher-absences:read', 'teacher-absences:create', 'teacher-absences:update', 'teacher-absences:delete',
      'agenda:read', 'agenda:create', 'agenda:update', 'agenda:delete',
      'grades:read',
      'discussions:read', 'discussions:create'
    ],
  },
  VIE_SCOLAIRE: {
    title: 'Accueil vie scolaire',
    badge: 'VIE SCOLAIRE',
    menu: [
      { label: 'Vie scolaire', path: '/absences', permission: 'absences:read' },
      { label: 'Notes (lecture)', path: '/grades', permission: 'grades:read' },
      { label: 'Communication', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: [
      { title: 'Absences des élèves', description: 'Total du jour, non justifiées', action: 'Gérer' },
      { title: 'Notes et devoirs', description: "Suivi des évaluations", action: 'Consulter' },
      { title: 'Discussions', description: 'Messages non lus', action: 'Répondre' },
    ],
    permissions: [
      'absences:read', 'absences:create', 'absences:update', 'absences:delete',
      'grades:read',
      'discussions:read', 'discussions:create',
      'subjects:read'
    ],
  },
  ENSEIGNANT: {
    title: 'Accueil enseignant',
    badge: 'ENSEIGNANT',
    menu: [
      { label: 'Mes classes', path: '/classes', permission: 'classes:read' },
      { label: 'Programmes et niveaux', path: '/programs', permission: 'programs:read' },
      { label: 'Matières et coefficients', path: '/subjects', permission: 'subjects:read' },
      { label: 'Emploi du temps', path: '/timetables', permission: 'timetables:read' },
      { label: 'Cahier de textes', path: '/homework', permission: 'homework:read' },
      { label: 'Notes', path: '/grades', permission: 'grades:read' },
      { label: 'Compétences', path: '/competencies', permission: 'competencies:read' },
      { label: 'Absences et punitions', path: '/absences', permission: 'absences:read' },
      { label: 'Communication', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: [
      { title: 'Mes cours du jour', description: 'Heure, classe, salle', action: 'Voir la semaine' },
      { title: 'Appel en cours', description: 'Effectif, absents, retards', action: "Saisir ou modifier l'appel" },
      { title: 'Devoirs et DS', description: 'Classe, intitulé, date', action: 'Gérer' },
      { title: 'Copies à corriger', description: 'Classe, nombre de copies', action: 'Ouvrir les copies' },
      { title: 'Notes à saisir', description: 'Classe, devoir, notes manquantes', action: 'Saisir les notes' },
      { title: 'Compétences', description: 'Classe, compétence', action: 'Évaluer' },
      { title: 'Agenda et informations', description: 'Événements, réunions', action: 'Consulter' },
      { title: 'Discussions', description: 'Messages non lus', action: 'Répondre' },
    ],
    permissions: [
      'classes:read',
      'timetables:read',
      'homework:read', 'homework:create', 'homework:update', 'homework:delete',
      'grades:read', 'grades:create', 'grades:update', 'grades:delete',
      'competencies:read', 'competencies:create', 'competencies:update',
      'absences:read', 'absences:create', 'absences:update',
      'teacher-absences:read', 'teacher-absences:create',
      'agenda:read',
      'discussions:read', 'discussions:create',
      'subjects:read'
    ],
  },
  PARENT: {
    title: 'Accueil parent',
    badge: 'PARENT',
    menu: [
      { label: 'Suivi scolaire', path: '/', permission: 'home:read' },
      { label: 'Cahier de textes', path: '/homework', permission: 'homework:read' },
      { label: 'Notes', path: '/grades', permission: 'grades:read' },
      { label: 'Compétences', path: '/competencies', permission: 'competencies:read' },
      { label: 'Résultats', path: '/results', permission: 'results:read' },
      { label: 'Vie scolaire', path: '/absences', permission: 'absences:read' },
      { label: 'Communication', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: [
      { title: 'Emploi du temps', description: 'Heure, matière, salle', action: 'Voir la semaine' },
      { title: 'Absences et punitions', description: 'Type, date, justifié ou non', action: 'Voir le détail' },
      { title: 'Notes', description: 'Moyenne sur 20, dernières notes', action: 'Voir les notes' },
      { title: 'Travail à faire', description: 'Matière, consigne, échéance', action: 'Consulter' },
      { title: 'Prochains DS', description: 'Date, matière, heure', action: 'Consulter' },
      { title: 'Évaluations', description: 'Matière, niveau acquis', action: 'Voir les compétences' },
      { title: 'Agenda et informations', description: 'Événements, sondages', action: 'Voir tout' },
      { title: 'Discussions et cantine', description: 'Messages non lus, menu du jour', action: 'Ouvrir' },
    ],
    permissions: [
      'home:read',
      'timetables:read',
      'homework:read',
      'grades:read',
      'competencies:read',
      'results:read',
      'absences:read',
      'agenda:read',
      'discussions:read', 'discussions:create',
      'subjects:read'
    ],
  },
  ELEVE: {
    title: 'Accueil élève',
    badge: 'ÉLÈVE',
    menu: [
      { label: 'Mes données', path: '/my-data', permission: 'home:read' },
      { label: 'Cahier de textes', path: '/homework', permission: 'homework:read' },
      { label: 'Notes', path: '/grades', permission: 'grades:read' },
      { label: 'Compétences', path: '/competencies', permission: 'competencies:read' },
      { label: 'Résultats', path: '/results', permission: 'results:read' },
      { label: 'Vie scolaire', path: '/absences', permission: 'absences:read' },
      { label: 'Stage', path: '/internship', permission: 'internship:read' },
      { label: 'Communication', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: [
      { title: 'Emploi du temps', description: 'Heure, matière, salle', action: 'Voir la semaine' },
      { title: 'Travail à faire', description: 'Matière, consigne, échéance, fait ou à faire', action: 'Voir le travail' },
      { title: 'Prochains DS', description: 'Date, matière, heure', action: 'Voir tous les DS' },
      { title: 'Notes', description: 'Moyenne sur 20, dernières notes', action: 'Voir les notes' },
      { title: 'Évaluations', description: 'Matière, niveau acquis', action: 'Voir les compétences' },
      { title: 'Absences et punitions', description: 'Type, date, justifié ou non', action: 'Voir le détail' },
      { title: 'Agenda et informations', description: 'Événements, sondages', action: 'Voir tout' },
      { title: 'Discussions et cantine', description: 'Messages non lus, menu du jour', action: 'Ouvrir' },
    ],
    permissions: [
      'home:read',
      'timetables:read',
      'homework:read', 'homework:update',
      'grades:read',
      'competencies:read',
      'results:read',
      'absences:read',
      'agenda:read',
      'internship:read',
      'discussions:read', 'discussions:create',
      'subjects:read'
    ],
  },
};

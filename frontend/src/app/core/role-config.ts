export interface MenuItem {
  label: string;
  path: string;
  permission?: string;
}

export interface RoleConfig {
  title: string;
  badge: string;
  menu: MenuItem[];
  cards: string[];
  permissions: string[];
}

export const ROLE_CONFIGS: Record<string, RoleConfig> = {
  ADMIN: {
    title: 'Accueil administrateur',
    badge: 'ADMIN',
    menu: [
      { label: 'Utilisateurs et rôles', path: '/users', permission: 'users:read' },
      { label: 'Classes, matières, inscriptions', path: '/classes', permission: 'classes:read' },
      { label: 'Notes et évaluations', path: '/grades', permission: 'grades:read' },
      { label: 'Absences et punitions', path: '/absences', permission: 'absences:read' },
      { label: 'Agenda, informations, cantine', path: '/info', permission: 'info:read' },
      { label: 'Discussions', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: ['Emploi du temps', 'Prochains DS', 'Travail à faire', 'Absences et punitions', 'Dernières notes', 'Dernières évaluations', 'Agenda', 'Informations et sondages', 'Discussions', 'Menu de la cantine'],
    permissions: ['users:read', 'users:create', 'users:update', 'users:delete', 'classes:read', 'classes:create', 'classes:update', 'classes:delete', 'timetable:read', 'grades:read', 'grades:create', 'grades:update', 'grades:delete', 'absences:read', 'absences:create', 'absences:update', 'absences:delete', 'info:read', 'info:create', 'info:update', 'info:delete', 'discussions:read', 'discussions:create'],
  },
  VIE_SCOLAIRE: {
    title: 'Accueil vie scolaire',
    badge: 'VIE_SCOLAIRE',
    menu: [
      { label: 'Classes, matières, inscriptions', path: '/classes', permission: 'classes:read' },
      { label: 'Absences et punitions', path: '/absences', permission: 'absences:read' },
      { label: 'Agenda, informations, cantine', path: '/info', permission: 'info:read' },
      { label: 'Discussions', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: ['Emploi du temps', 'Absences et punitions', 'Agenda', 'Informations et sondages', 'Discussions', 'Menu de la cantine'],
    permissions: ['classes:read', 'timetable:read', 'absences:read', 'absences:create', 'absences:update', 'info:read', 'info:create', 'discussions:read', 'discussions:create'],
  },
  ENSEIGNANT: {
    title: 'Accueil enseignant',
    badge: 'ENSEIGNANT',
    menu: [
      { label: 'Mes classes', path: '/classes', permission: 'classes:read' },
      { label: 'Cahier de textes', path: '/timetable', permission: 'timetable:read' },
      { label: 'Notes et évaluations', path: '/grades', permission: 'grades:read' },
      { label: 'Absences et punitions', path: '/absences', permission: 'absences:read' },
      { label: 'Discussions', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: ['Emploi du temps', 'Travail à faire', 'Absences et punitions', 'Dernières notes', 'Dernières évaluations', 'Discussions'],
    permissions: ['classes:read', 'timetable:read', 'grades:read', 'grades:create', 'grades:update', 'absences:read', 'absences:create', 'absences:update', 'discussions:read', 'discussions:create'],
  },
  PARENT: {
    title: 'Accueil parent',
    badge: 'PARENT',
    menu: [
      { label: 'Mes données', path: '/', permission: 'timetable:read' },
      { label: 'Cahier de textes', path: '/timetable', permission: 'timetable:read' },
      { label: 'Notes', path: '/grades', permission: 'grades:read' },
      { label: 'Compétences', path: '/evaluations', permission: 'grades:read' },
      { label: 'Résultats', path: '/results', permission: 'grades:read' },
      { label: 'Vie scolaire', path: '/absences', permission: 'absences:read' },
      { label: 'Stage', path: '/internship', permission: 'info:read' },
      { label: 'Communication', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: ['Emploi du temps', 'Prochains DS', 'Travail à faire', 'Absences et punitions', 'Dernières notes', 'Dernières évaluations', 'Agenda', 'Informations et sondages', 'Discussions', 'Menu de la cantine'],
    permissions: ['timetable:read', 'grades:read', 'absences:read', 'discussions:read'],
  },
  ELEVE: {
    title: 'Accueil élève',
    badge: 'ELEVE',
    menu: [
      { label: 'Mes données', path: '/', permission: 'timetable:read' },
      { label: 'Cahier de textes', path: '/timetable', permission: 'timetable:read' },
      { label: 'Notes', path: '/grades', permission: 'grades:read' },
      { label: 'Compétences', path: '/evaluations', permission: 'grades:read' },
      { label: 'Résultats', path: '/results', permission: 'grades:read' },
      { label: 'Vie scolaire', path: '/absences', permission: 'absences:read' },
      { label: 'Stage', path: '/internship', permission: 'info:read' },
      { label: 'Communication', path: '/discussions', permission: 'discussions:read' },
    ],
    cards: ['Emploi du temps', 'Prochains DS', 'Travail à faire', 'Absences et punitions', 'Dernières notes', 'Dernières évaluations', 'Agenda', 'Informations et sondages', 'Discussions', 'Menu de la cantine'],
    permissions: ['timetable:read', 'grades:read', 'absences:read', 'travail:read', 'travail:update', 'discussions:read', 'discussions:create'],
  },
};

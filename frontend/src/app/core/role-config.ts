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
    ],
    cards: ['Emploi du temps', 'Prochains DS', 'Travail à faire', 'Absences et punitions', 'Dernières notes', 'Dernières évaluations', 'Agenda', 'Informations et sondages', 'Discussions', 'Menu de la cantine'],
    permissions: [
      'users:read', 'users:create', 'users:update', 'users:delete',
      'classes:read', 'classes:create', 'classes:update', 'classes:delete',
      'grades:read',
      'absences:read', 'absences:create', 'absences:update', 'absences:delete',
      'info:read', 'info:create', 'info:update', 'info:delete',
      'discussions:read', 'discussions:create'
    ],
  },
  VIE_SCOLAIRE: {
    title: 'Accueil vie scolaire',
    badge: 'VIE SCOLAIRE',
    menu: [
      { label: 'Notes et évaluations', path: '/grades', permission: 'grades:read' },
      { label: 'Absences et punitions', path: '/absences', permission: 'absences:read' },
    ],
    cards: ['Emploi du temps', 'Prochains DS', 'Travail à faire', 'Absences et punitions', 'Dernières notes', 'Dernières évaluations', 'Agenda', 'Informations et sondages', 'Discussions', 'Menu de la cantine'],
    permissions: [
      'grades:read',
      'absences:read', 'absences:create', 'absences:update', 'absences:delete',
      'info:read', 'info:create', 'info:update', 'info:delete',
      'discussions:read', 'discussions:create'
    ],
  },
  ENSEIGNANT: {
    title: 'Accueil enseignant',
    badge: 'ENSEIGNANT',
    menu: [
      { label: 'Classes, matières, inscriptions', path: '/classes', permission: 'classes:read' },
      { label: 'Notes et évaluations', path: '/grades', permission: 'grades:read' },
      { label: 'Absences et punitions', path: '/absences', permission: 'absences:read' },
    ],
    cards: ['Emploi du temps', 'Prochains DS', 'Travail à faire', 'Absences et punitions', 'Dernières notes', 'Dernières évaluations', 'Agenda', 'Informations et sondages', 'Discussions', 'Menu de la cantine'],
    permissions: [
      'classes:read',
      'grades:read', 'grades:create', 'grades:update', 'grades:delete',
      'absences:read', 'absences:create', 'absences:update',
      'info:read',
      'discussions:read', 'discussions:create'
    ],
  },
  PARENT: {
    title: 'Accueil parent',
    badge: 'PARENT',
    menu: [
      { label: 'Notes et évaluations', path: '/grades', permission: 'grades:read' },
      { label: 'Absences et punitions', path: '/absences', permission: 'absences:read' },
    ],
    cards: ['Emploi du temps', 'Prochains DS', 'Travail à faire', 'Absences et punitions', 'Dernières notes', 'Dernières évaluations', 'Agenda', 'Informations et sondages', 'Discussions', 'Menu de la cantine'],
    permissions: [
      'grades:read',
      'absences:read',
      'info:read',
      'discussions:read', 'discussions:create'
    ],
  },
  ELEVE: {
    title: 'Accueil élève',
    badge: 'ÉLÈVE',
    menu: [
      { label: 'Notes et évaluations', path: '/grades', permission: 'grades:read' },
      { label: 'Absences et punitions', path: '/absences', permission: 'absences:read' },
    ],
    cards: ['Emploi du temps', 'Prochains DS', 'Travail à faire', 'Absences et punitions', 'Dernières notes', 'Dernières évaluations', 'Agenda', 'Informations et sondages', 'Discussions', 'Menu de la cantine'],
    permissions: [
      'grades:read',
      'absences:read',
      'info:read',
      'discussions:read', 'discussions:create'
    ],
  },
};

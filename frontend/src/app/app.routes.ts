import { Routes } from '@angular/router';
import { HomePage } from './features/home/home.page';
import { authGuard } from './core/auth.guard';
import { roleGuard } from './core/role.guard';
import { UnauthorizedPageComponent } from './features/unauthorized/unauthorized.page';

export const routes: Routes = [
  { path: '', component: HomePage, canActivate: [authGuard] },
  {
    path: 'users',
    loadComponent: () => import('./features/users/user-list.component').then((m) => m.UserListComponent),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN'] },
  },
  {
    path: 'classes',
    loadComponent: () => import('./features/classes/class-list.component').then((m) => m.ClassListComponent),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'ENSEIGNANT'] },
  },
  {
    path: 'enrollments',
    loadComponent: () => import('./features/enrollments/enrollment-admin.component').then((m) => m.EnrollmentAdminComponent),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN'] },
  },
  {
    path: 'timetables',
    loadComponent: () => import('./features/timetable/timetable.page').then((m) => m.TimetablePage),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'ENSEIGNANT', 'ELEVE', 'PARENT'] },
  },
  {
    path: 'agenda',
    loadComponent: () => import('./features/placeholder/placeholder.page').then((m) => m.PlaceholderPage),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'VIE_SCOLAIRE', 'ENSEIGNANT', 'PARENT', 'ELEVE'], title: 'Agenda et cantine' },
  },
  {
    path: 'homework',
    loadComponent: () => import('./features/placeholder/placeholder.page').then((m) => m.PlaceholderPage),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'ENSEIGNANT', 'ELEVE', 'PARENT'], title: 'Cahier de textes' },
  },
  {
    path: 'competencies',
    loadComponent: () => import('./features/placeholder/placeholder.page').then((m) => m.PlaceholderPage),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'ENSEIGNANT', 'ELEVE', 'PARENT'], title: 'Compétences' },
  },
  {
    path: 'results',
    loadComponent: () => import('./features/placeholder/placeholder.page').then((m) => m.PlaceholderPage),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ELEVE', 'PARENT'], title: 'Résultats' },
  },
  {
    path: 'my-data',
    loadComponent: () => import('./features/placeholder/placeholder.page').then((m) => m.PlaceholderPage),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ELEVE'], title: 'Mes données' },
  },
  {
    path: 'internship',
    loadComponent: () => import('./features/placeholder/placeholder.page').then((m) => m.PlaceholderPage),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ELEVE'], title: 'Stage' },
  },
  {
    path: 'grades',
    loadComponent: () => import('./features/grades/grade-list.component').then((m) => m.GradeListComponent),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'VIE_SCOLAIRE', 'ENSEIGNANT', 'PARENT', 'ELEVE'] },
  },
  {
    path: 'absences',
    loadComponent: () => import('./features/absences/absence-list.component').then((m) => m.AbsenceListComponent),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'VIE_SCOLAIRE', 'ENSEIGNANT', 'PARENT', 'ELEVE'] },
  },
  {
    path: 'teacher-absences',
    loadComponent: () => import('./features/teacher-absences/teacher-absence-list.component').then((m) => m.TeacherAbsenceListComponent),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'ENSEIGNANT'] },
  },
  {
    path: 'discussions',
    loadComponent: () => import('./features/placeholder/placeholder.page').then((m) => m.PlaceholderPage),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'VIE_SCOLAIRE', 'ENSEIGNANT', 'PARENT', 'ELEVE'], title: 'Communication' },
  },
  {
    path: 'programs',
    loadComponent: () => import('./features/programs/program-list.component').then((m) => m.ProgramListComponent),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'ENSEIGNANT'] },
  },
  {
    path: 'subjects',
    loadComponent: () => import('./features/subjects/subject-list.component').then((m) => m.SubjectListComponent),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN', 'ENSEIGNANT'] },
  },
  { path: 'unauthorized', component: UnauthorizedPageComponent },
  { path: '**', redirectTo: '' },
];

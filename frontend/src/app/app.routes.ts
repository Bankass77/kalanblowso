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
  { path: 'unauthorized', component: UnauthorizedPageComponent },
  { path: '**', redirectTo: '' },
];

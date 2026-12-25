import { Routes } from '@angular/router';
import { HomePage } from './features/home/home.page';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', component: HomePage, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];

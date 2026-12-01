import { Routes } from '@angular/router';

import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'welcome' },
  {
    path: 'login',
    title: 'Aanmelden · Maaltijdbox',
    loadComponent: () => import('./features/login/login').then((m) => m.Login)
  },
  {
    path: 'welcome',
    title: 'Overzicht · Maaltijdbox',
    canActivate: [authGuard],
    loadComponent: () => import('./features/welcome/welcome').then((m) => m.Welcome)
  },
  {
    path: 'weekmenu',
    title: 'Weekmenu · Maaltijdbox',
    canActivate: [authGuard],
    loadComponent: () => import('./features/weekmenu/weekmenu').then((m) => m.Weekmenu)
  },
  { path: '**', redirectTo: 'welcome' }
];

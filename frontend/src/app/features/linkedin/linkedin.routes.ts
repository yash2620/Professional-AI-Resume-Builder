import { Routes } from '@angular/router';

export const LINKEDIN_ROUTES: Routes = [
  { path: '', loadComponent: () => import('./linkedin.component').then(m => m.LinkedinComponent) },
];

import { Routes } from '@angular/router';

export const ATS_ROUTES: Routes = [
  { path: '', loadComponent: () => import('./ats-analyzer.component').then(m => m.AtsAnalyzerComponent) },
];

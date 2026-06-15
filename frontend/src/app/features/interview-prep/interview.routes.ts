import { Routes } from '@angular/router';

export const INTERVIEW_ROUTES: Routes = [
  { path: '', loadComponent: () => import('./interview.component').then(m => m.InterviewComponent) },
];

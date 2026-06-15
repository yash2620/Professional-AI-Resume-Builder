import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { LayoutComponent } from './layouts/layout.component';

export const routes: Routes = [
  { path: '', redirectTo: '/auth/login', pathMatch: 'full' },
  {
    path: 'auth',
    loadChildren: () => import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES),
  },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      {
        path: 'dashboard',
        loadChildren: () => import('./features/dashboard/dashboard.routes').then(m => m.DASHBOARD_ROUTES),
      },
      {
        path: 'builder',
        loadChildren: () => import('./features/resume-builder/resume-builder.routes').then(m => m.RESUME_ROUTES),
      },
      {
        path: 'ats',
        loadChildren: () => import('./features/ats-analyzer/ats.routes').then(m => m.ATS_ROUTES),
      },
      {
        path: 'interview',
        loadChildren: () => import('./features/interview-prep/interview.routes').then(m => m.INTERVIEW_ROUTES),
      },
      {
        path: 'cover-letter',
        loadChildren: () => import('./features/cover-letter/cover-letter.routes').then(m => m.COVER_LETTER_ROUTES),
      },
      {
        path: 'linkedin',
        loadChildren: () => import('./features/linkedin/linkedin.routes').then(m => m.LINKEDIN_ROUTES),
      },
    ],
  },
];

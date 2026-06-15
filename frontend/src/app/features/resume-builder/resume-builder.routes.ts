import { Routes } from '@angular/router';

export const RESUME_ROUTES: Routes = [
  { path: 'new', loadComponent: () => import('./resume-editor.component').then(m => m.ResumeEditorComponent) },
  { path: ':id', loadComponent: () => import('./resume-editor.component').then(m => m.ResumeEditorComponent) },
  { path: '', loadComponent: () => import('./resume-list.component').then(m => m.ResumeListComponent) },
];

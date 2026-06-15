import { Routes } from '@angular/router';

export const COVER_LETTER_ROUTES: Routes = [
  { path: '', loadComponent: () => import('./cover-letter.component').then(m => m.CoverLetterComponent) },
];

import { Component, signal } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../core/auth/auth.service';
import { NgClass } from '@angular/common';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, NgClass],
  template: `
    <div class="flex h-screen bg-gray-50">
      <aside class="w-64 bg-white border-r border-gray-200 flex flex-col" [class.hidden]="!sidebarOpen()">
        <div class="p-6 border-b border-gray-200">
          <h1 class="text-xl font-bold text-indigo-600">ResumeAI</h1>
        </div>
        <nav class="flex-1 p-4 space-y-1">
          @for (item of navItems; track item.path) {
            <a [routerLink]="item.path" routerLinkActive="bg-indigo-50 text-indigo-700"
               class="flex items-center gap-3 px-4 py-3 rounded-lg text-gray-600 hover:bg-gray-50 transition-colors">
              <span class="text-lg">{{ item.icon }}</span>
              <span class="font-medium">{{ item.label }}</span>
            </a>
          }
        </nav>
        <div class="p-4 border-t border-gray-200">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 bg-indigo-100 rounded-full flex items-center justify-center text-indigo-600 font-bold">
              {{ (authService.currentUser()?.name || 'U').charAt(0) }}
            </div>
            <div class="flex-1 min-w-0">
              <p class="text-sm font-medium text-gray-900 truncate">{{ authService.currentUser()?.name }}</p>
              <p class="text-xs text-gray-500 truncate">{{ authService.currentUser()?.email }}</p>
            </div>
          </div>
          <button (click)="authService.logout()"
                  class="mt-3 w-full text-sm text-red-600 hover:text-red-700 font-medium text-left">
            Sign out
          </button>
        </div>
      </aside>
      <main class="flex-1 overflow-auto">
        <router-outlet></router-outlet>
      </main>
    </div>
  `,
})
export class LayoutComponent {
  sidebarOpen = signal(true);
  authService: AuthService;
  navItems = [
    { path: '/dashboard', label: 'Dashboard', icon: '📊' },
    { path: '/builder', label: 'Resume Builder', icon: '📝' },
    { path: '/ats', label: 'ATS Analyzer', icon: '🎯' },
    { path: '/interview', label: 'Interview Prep', icon: '💬' },
    { path: '/cover-letter', label: 'Cover Letters', icon: '✉️' },
    { path: '/linkedin', label: 'LinkedIn', icon: '🔗' },
  ];

  constructor(authService: AuthService) {
    this.authService = authService;
  }
}

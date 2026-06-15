import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api/api.service';
import { LinkedinOptimization } from '../../shared/models/resume.model';

@Component({
  selector: 'app-linkedin',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="p-8">
      <h1 class="text-2xl font-bold text-gray-900 mb-2">LinkedIn Optimizer</h1>
      <p class="text-gray-500 mb-6">Optimize your LinkedIn profile for your target role</p>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h2 class="text-lg font-semibold text-gray-900 mb-4">Target Role</h2>
          <div class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">Target Job Title / Role</label>
              <input [(ngModel)]="targetRole" name="targetRole"
                     class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none"
                     placeholder="e.g. Senior Software Engineer">
            </div>
            <button (click)="optimize()" [disabled]="loading || !targetRole"
                    class="w-full bg-indigo-600 text-white py-3 rounded-lg font-medium hover:bg-indigo-700 transition-colors disabled:opacity-50">
              {{ loading ? 'Generating...' : 'Optimize LinkedIn' }}
            </button>
          </div>
        </div>

        <div class="space-y-4">
          @if (result) {
            <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
              <h2 class="text-lg font-semibold text-gray-900 mb-4">Headline</h2>
              <p class="text-gray-700 whitespace-pre-wrap">{{ result.headline }}</p>
            </div>
            <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
              <h2 class="text-lg font-semibold text-gray-900 mb-4">About Section</h2>
              <p class="text-gray-700 whitespace-pre-wrap">{{ result.aboutSection }}</p>
            </div>
            @if (result.recommendedSkills?.length) {
              <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
                <h2 class="text-lg font-semibold text-gray-900 mb-4">Recommended Skills</h2>
                <div class="flex flex-wrap gap-2">
                  @for (skill of result.recommendedSkills; track skill) {
                    <span class="px-3 py-1 bg-indigo-50 text-indigo-700 rounded-full text-sm">{{ skill }}</span>
                  }
                </div>
              </div>
            }
          } @else {
            <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-12 text-center text-gray-400">
              <p class="text-4xl mb-3">🔗</p>
              <p>Enter a target role to get started</p>
            </div>
          }
        </div>
      </div>
    </div>
  `,
})
export class LinkedinComponent {
  private api = inject(ApiService);
  targetRole = '';
  loading = false;
  result: LinkedinOptimization | null = null;

  optimize(): void {
    this.loading = true;
    this.api.post<LinkedinOptimization>('/linkedin/optimize', {
      targetRole: this.targetRole,
    }).subscribe({
      next: (res) => { this.result = res.data; this.loading = false; },
      error: () => this.loading = false,
    });
  }
}

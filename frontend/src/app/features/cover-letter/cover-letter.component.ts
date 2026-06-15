import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api/api.service';
import { CoverLetter } from '../../shared/models/resume.model';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-cover-letter',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="p-8">
      <h1 class="text-2xl font-bold text-gray-900 mb-2">Cover Letter Generator</h1>
      <p class="text-gray-500 mb-6">Generate job-specific cover letters</p>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="space-y-6">
          <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
            <h2 class="text-lg font-semibold text-gray-900 mb-4">Details</h2>
            <div class="space-y-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Company Name</label>
                <input [(ngModel)]="companyName" name="companyName"
                       class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none"
                       placeholder="Acme Corp">
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Tone</label>
                <select [(ngModel)]="tone"
                        class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none">
                  <option value="professional">Professional</option>
                  <option value="enthusiastic">Enthusiastic</option>
                  <option value="concise">Concise</option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Job Description</label>
                <textarea [(ngModel)]="jobDescription" rows="8"
                          class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none resize-none"
                          placeholder="Paste job description here..."></textarea>
              </div>
              <button (click)="generate()" [disabled]="loading || !jobDescription || !companyName"
                      class="w-full bg-indigo-600 text-white py-3 rounded-lg font-medium hover:bg-indigo-700 transition-colors disabled:opacity-50">
                {{ loading ? 'Generating...' : 'Generate Cover Letter' }}
              </button>
            </div>
          </div>
        </div>

        <div class="space-y-4">
          @if (currentLetter) {
            <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
              <div class="flex items-center justify-between mb-4">
                <h2 class="text-lg font-semibold text-gray-900">Your Cover Letter</h2>
                <a [href]="apiUrl + '/export/cover-letter/' + currentLetter.id + '/pdf'"
                   target="_blank"
                   class="text-sm text-indigo-600 hover:text-indigo-700 font-medium">
                  Export PDF →
                </a>
              </div>
              <textarea [(ngModel)]="editableContent" rows="20"
                        class="w-full px-4 py-3 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none resize-none font-mono text-sm"></textarea>
              <button (click)="updateLetter()"
                      class="mt-3 bg-indigo-600 text-white px-6 py-2 rounded-lg text-sm font-medium hover:bg-indigo-700 transition-colors">
                Save Changes
              </button>
            </div>
          } @else {
            <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-12 text-center text-gray-400">
              <p class="text-4xl mb-3">✉️</p>
              <p>Generate a cover letter to see it here</p>
            </div>
          }
        </div>
      </div>
    </div>
  `,
})
export class CoverLetterComponent {
  private api = inject(ApiService);
  readonly apiUrl = environment.apiUrl;
  companyName = '';
  jobDescription = '';
  tone = 'professional';
  loading = false;
  currentLetter: CoverLetter | null = null;
  editableContent = '';

  generate(): void {
    this.loading = true;
    this.api.post<CoverLetter>('/cover-letters/generate', {
      companyName: this.companyName,
      jobDescription: this.jobDescription,
      tone: this.tone,
    }).subscribe({
      next: (res) => {
        this.currentLetter = res.data;
        this.editableContent = res.data.content;
        this.loading = false;
      },
      error: () => this.loading = false,
    });
  }

  updateLetter(): void {
    if (!this.currentLetter) return;
    this.api.put<CoverLetter>(`/cover-letters/${this.currentLetter.id}`, {
      content: this.editableContent,
    }).subscribe(res => this.currentLetter = res.data);
  }
}

import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ApiService } from '../../core/api/api.service';
import { AtsAnalysis } from '../../shared/models/resume.model';

@Component({
  selector: 'app-ats-analyzer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="p-8">
      <h1 class="text-2xl font-bold text-gray-900 mb-2">ATS Analyzer</h1>
      <p class="text-gray-500 mb-6">Analyze your resume against any job description</p>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h2 class="text-lg font-semibold text-gray-900 mb-4">Job Description</h2>
          <textarea [(ngModel)]="jobDescription" rows="12"
                    placeholder="Paste the job description here..."
                    class="w-full px-4 py-3 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none resize-none"></textarea>
          @if (resumeId) {
            <p class="text-sm text-gray-500 mt-2 mb-3">Analyzing against Resume ID: {{ resumeId }}</p>
          }
          <button (click)="analyze()" [disabled]="loading || !jobDescription"
                  class="w-full bg-indigo-600 text-white py-3 rounded-lg font-medium hover:bg-indigo-700 transition-colors disabled:opacity-50 mt-4">
            {{ loading ? 'Analyzing...' : 'Analyze' }}
          </button>
        </div>

        @if (result) {
          <div class="space-y-4">
            <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
              <h2 class="text-lg font-semibold text-gray-900 mb-4">ATS Score</h2>
              <div class="flex items-center gap-4">
                <div class="text-5xl font-bold"
                     [class.text-green-600]="result.atsScore >= 80"
                     [class.text-yellow-600]="result.atsScore >= 50 && result.atsScore < 80"
                     [class.text-red-600]="result.atsScore < 50">
                  {{ result.atsScore }}
                </div>
                <div class="text-sm text-gray-500">
                  <p>Keyword Match: {{ result.keywordMatchPercentage }}%</p>
                  <p class="mt-1">
                    @if (result.atsScore >= 80) { Great match! }
                    @else if (result.atsScore >= 50) { Needs improvement }
                    @else { Poor match }
                  </p>
                </div>
              </div>
            </div>

            @if (result.matchedKeywords?.length) {
              <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
                <h3 class="font-semibold text-green-700 mb-3">✅ Matched Keywords</h3>
                <div class="flex flex-wrap gap-2">
                  @for (kw of result.matchedKeywords; track kw) {
                    <span class="px-3 py-1 bg-green-50 text-green-700 rounded-full text-sm">{{ kw }}</span>
                  }
                </div>
              </div>
            }

            @if (result.missingKeywords?.length) {
              <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
                <h3 class="font-semibold text-red-700 mb-3">❌ Missing Keywords</h3>
                <div class="flex flex-wrap gap-2">
                  @for (kw of result.missingKeywords; track kw) {
                    <span class="px-3 py-1 bg-red-50 text-red-700 rounded-full text-sm">{{ kw }}</span>
                  }
                </div>
              </div>
            }

            @if (result.recommendations?.length) {
              <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
                <h3 class="font-semibold text-indigo-700 mb-3">💡 Recommendations</h3>
                <ul class="space-y-2">
                  @for (rec of result.recommendations; track rec) {
                    <li class="flex items-start gap-2 text-sm text-gray-700">
                      <span class="text-indigo-500 mt-1">•</span>
                      {{ rec }}
                    </li>
                  }
                </ul>
              </div>
            }
          </div>
        }
      </div>

      @if (pastAnalyses.length > 0) {
        <div class="mt-8 bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h2 class="text-lg font-semibold text-gray-900 mb-4">Past Analyses</h2>
          <div class="space-y-3">
            @for (a of pastAnalyses; track a.id) {
              <div class="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                <div>
                  <span class="text-sm font-medium">Score: {{ a.atsScore }}</span>
                  <span class="text-xs text-gray-500 ml-3">{{ a.createdAt | date }}</span>
                </div>
                <span class="px-2 py-1 rounded text-xs font-medium"
                      [class.bg-green-50]="a.atsScore >= 80"
                      [class.text-green-700]="a.atsScore >= 80"
                      [class.bg-yellow-50]="a.atsScore < 80"
                      [class.text-yellow-700]="a.atsScore < 80">
                  {{ a.keywordMatchPercentage }}% match
                </span>
              </div>
            }
          </div>
        </div>
      }
    </div>
  `,
})
export class AtsAnalyzerComponent implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);
  jobDescription = '';
  loading = false;
  result: AtsAnalysis | null = null;
  pastAnalyses: AtsAnalysis[] = [];
  resumeId: string | null = null;

  ngOnInit(): void {
    this.resumeId = this.route.snapshot.queryParamMap.get('resumeId');
    this.api.get<AtsAnalysis[]>('/ats/analyses').subscribe(res => this.pastAnalyses = res.data);
  }

  analyze(): void {
    this.loading = true;
    this.api.post<AtsAnalysis>('/ats/analyze', {
      resumeId: this.resumeId,
      jobDescription: this.jobDescription,
    }).subscribe({
      next: (res) => { this.result = res.data; this.loading = false; },
      error: () => this.loading = false,
    });
  }
}

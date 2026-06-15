import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api/api.service';
import { QuestionSet } from '../../shared/models/resume.model';

@Component({
  selector: 'app-interview',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="p-8">
      <h1 class="text-2xl font-bold text-gray-900 mb-2">Interview Preparation</h1>
      <p class="text-gray-500 mb-6">Generate practice questions tailored to any role</p>

      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h3 class="font-semibold text-gray-900 mb-4">Generate Questions</h3>
          <div class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">Paste Job Description</label>
              <textarea [(ngModel)]="jobDescription" rows="6"
                        class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none resize-none"
                        placeholder="Paste job description here..."></textarea>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">Question Type</label>
              <select [(ngModel)]="questionType"
                      class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none">
                <option value="technical">Technical</option>
                <option value="behavioral">Behavioral</option>
                <option value="hr">HR / General</option>
                <option value="mixed">Mixed</option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">Number of Questions</label>
              <input type="number" [(ngModel)]="count" min="1" max="20"
                     class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none">
            </div>
            <button (click)="generate()" [disabled]="loading || !jobDescription"
                    class="w-full bg-indigo-600 text-white py-3 rounded-lg font-medium hover:bg-indigo-700 transition-colors disabled:opacity-50">
              {{ loading ? 'Generating...' : 'Generate Questions' }}
            </button>
          </div>
        </div>

        <div class="lg:col-span-2 space-y-4">
          @if (currentQuestions) {
            <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
              <h2 class="text-lg font-semibold text-gray-900 mb-4">
                {{ currentQuestions.questionType | titlecase }} Questions
              </h2>
              <div class="space-y-4">
                @for (q of currentQuestions.questions; track q; let i = $index) {
                  <div class="border border-gray-200 rounded-lg p-4">
                    <p class="font-medium text-gray-900 mb-1">
                      {{ i + 1 }}. {{ q.question || q.question_text }}
                    </p>
                    @if (q.category) {
                      <span class="text-xs px-2 py-1 bg-gray-100 rounded mr-2">{{ q.category }}</span>
                    }
                    @if (q.difficulty) {
                      <span class="text-xs px-2 py-1 rounded"
                            [class.bg-green-50]="q.difficulty === 'easy'"
                            [class.bg-yellow-50]="q.difficulty === 'medium'"
                            [class.bg-red-50]="q.difficulty === 'hard'">
                        {{ q.difficulty }}
                      </span>
                    }
                    @if (expanded[i]) {
                      <div class="mt-3 p-3 bg-gray-50 rounded-lg">
                        @if (q.answer) {
                          <p class="text-sm text-gray-700"><strong>Answer:</strong> {{ q.answer }}</p>
                        }
                        @if (q.explanation) {
                          <p class="text-sm text-gray-500 mt-2"><strong>Tip:</strong> {{ q.explanation }}</p>
                        }
                      </div>
                    }
                    <button (click)="toggleAnswer(i)"
                            class="text-sm text-indigo-600 hover:text-indigo-700 mt-2 font-medium">
                      {{ expanded[i] ? 'Hide answer' : 'Show answer' }}
                    </button>
                  </div>
                }
              </div>
            </div>
          } @else {
            <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-12 text-center text-gray-400">
              <p class="text-4xl mb-3">💬</p>
              <p>Generate questions to see them here</p>
            </div>
          }
        </div>
      </div>
    </div>
  `,
})
export class InterviewComponent {
  private api = inject(ApiService);
  jobDescription = '';
  questionType = 'technical';
  count = 5;
  loading = false;
  currentQuestions: any = null;
  expanded: boolean[] = [];

  generate(): void {
    this.loading = true;
    this.api.post<QuestionSet>('/interview/generate', {
      jobDescription: this.jobDescription,
      questionType: this.questionType,
      count: this.count,
    }).subscribe({
      next: (res) => {
        this.currentQuestions = res.data;
        this.expanded = new Array(res.data.questions.length).fill(false);
        this.loading = false;
      },
      error: () => this.loading = false,
    });
  }

  toggleAnswer(index: number): void {
    this.expanded[index] = !this.expanded[index];
  }
}

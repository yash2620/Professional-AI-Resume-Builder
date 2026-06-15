import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api/api.service';
import { Resume } from '../../shared/models/resume.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="p-8">
      <div class="flex items-center justify-between mb-8">
        <div>
          <h1 class="text-2xl font-bold text-gray-900">Dashboard</h1>
          <p class="text-gray-500">Manage your resumes and AI tools</p>
        </div>
        <a routerLink="/builder/new"
           class="bg-indigo-600 text-white px-6 py-3 rounded-lg font-medium hover:bg-indigo-700 transition-colors">
          + New Resume
        </a>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
          <div class="text-3xl mb-2">📝</div>
          <div class="text-2xl font-bold text-gray-900">{{ resumes.length }}</div>
          <div class="text-gray-500 text-sm">Total Resumes</div>
        </div>
        <a routerLink="/ats" class="bg-white rounded-xl shadow-sm p-6 border border-gray-100 hover:shadow-md transition-shadow">
          <div class="text-3xl mb-2">🎯</div>
          <div class="text-2xl font-bold text-gray-900">ATS Analyzer</div>
          <div class="text-gray-500 text-sm">Optimize your resume</div>
        </a>
        <a routerLink="/interview" class="bg-white rounded-xl shadow-sm p-6 border border-gray-100 hover:shadow-md transition-shadow">
          <div class="text-3xl mb-2">💬</div>
          <div class="text-2xl font-bold text-gray-900">Interview Prep</div>
          <div class="text-gray-500 text-sm">Practice questions</div>
        </a>
      </div>

      <div class="bg-white rounded-xl shadow-sm border border-gray-100">
        <div class="px-6 py-4 border-b border-gray-100">
          <h2 class="text-lg font-semibold text-gray-900">Your Resumes</h2>
        </div>
        <div class="divide-y divide-gray-100">
          @for (resume of resumes; track resume.id) {
            <a [routerLink]="['/builder', resume.id]"
               class="flex items-center justify-between px-6 py-4 hover:bg-gray-50 transition-colors">
              <div>
                <p class="font-medium text-gray-900">{{ resume.title }}</p>
                <p class="text-sm text-gray-500">{{ resume.status }} | {{ resume.updatedAt | date }}</p>
              </div>
              @if (resume.atsScore != null) {
                <span class="px-3 py-1 rounded-full text-sm font-medium"
                      [class.bg-green-50]="resume.atsScore >= 80"
                      [class.text-green-700]="resume.atsScore >= 80"
                      [class.bg-yellow-50]="resume.atsScore < 80"
                      [class.text-yellow-700]="resume.atsScore < 80">
                  ATS: {{ resume.atsScore }}
                </span>
              }
            </a>
          } @empty {
            <div class="px-6 py-12 text-center text-gray-500">
              <p class="text-lg mb-2">No resumes yet</p>
              <a routerLink="/builder/new" class="text-indigo-600 font-medium hover:underline">Create your first resume</a>
            </div>
          }
        </div>
      </div>
    </div>
  `,
})
export class DashboardComponent implements OnInit {
  private api = inject(ApiService);
  resumes: Resume[] = [];

  ngOnInit(): void {
    this.api.get<Resume[]>('/resumes').subscribe(res => this.resumes = res.data);
  }
}

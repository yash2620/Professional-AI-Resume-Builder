import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api/api.service';
import { Resume } from '../../shared/models/resume.model';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-resume-list',
  standalone: true,
  imports: [RouterLink, DatePipe],
  template: `
    <div class="p-8">
      <div class="flex items-center justify-between mb-6">
        <h1 class="text-2xl font-bold text-gray-900">Resumes</h1>
        <a routerLink="/builder/new"
           class="bg-indigo-600 text-white px-6 py-2 rounded-lg font-medium hover:bg-indigo-700 transition-colors">
          + New Resume
        </a>
      </div>
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        @for (resume of resumes; track resume.id) {
          <a [routerLink]="['/builder', resume.id]"
             class="bg-white rounded-xl shadow-sm border border-gray-100 p-6 hover:shadow-md transition-shadow">
            <h3 class="font-semibold text-gray-900 mb-2">{{ resume.title }}</h3>
            <p class="text-sm text-gray-500 mb-3">{{ resume.status }}</p>
            @if (resume.atsScore != null) {
              <span class="text-sm font-medium" [class.text-green-600]="resume.atsScore >= 80">
                ATS Score: {{ resume.atsScore }}
              </span>
            }
          </a>
        } @empty {
          <div class="col-span-full text-center py-12 text-gray-500">
            <p class="text-lg mb-2">No resumes yet</p>
            <a routerLink="/builder/new" class="text-indigo-600 font-medium">Create one</a>
          </div>
        }
      </div>
    </div>
  `,
})
export class ResumeListComponent implements OnInit {
  private api = inject(ApiService);
  resumes: Resume[] = [];

  ngOnInit(): void {
    this.api.get<Resume[]>('/resumes').subscribe(res => this.resumes = res.data);
  }
}

import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApiService } from '../../core/api/api.service';
import { Resume } from '../../shared/models/resume.model';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-resume-editor',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div class="p-8">
      <div class="flex items-center justify-between mb-6">
        <div>
          <a routerLink="/builder" class="text-sm text-indigo-600 hover:underline mb-1 block">← Back to Resumes</a>
          <h1 class="text-2xl font-bold text-gray-900">{{ isNew ? 'New Resume' : 'Edit Resume' }}</h1>
        </div>
        <div class="flex gap-3">
          @if (!isNew) {
            <a [routerLink]="['/ats']" [queryParams]="{resumeId: resumeId}"
               class="px-4 py-2 border border-indigo-300 text-indigo-600 rounded-lg hover:bg-indigo-50 transition-colors">
              ATS Analysis
            </a>
            <a [href]="apiUrl + '/export/resume/' + resumeId + '/pdf'"
               target="_blank"
               class="px-4 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors">
              Export PDF
            </a>
            <a [href]="apiUrl + '/export/resume/' + resumeId + '/docx'"
               target="_blank"
               class="px-4 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors">
              Export DOCX
            </a>
          }
        </div>
      </div>
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6 space-y-4">
          <h2 class="text-lg font-semibold text-gray-900 mb-4">Resume Details</h2>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Title</label>
            <input [(ngModel)]="form.title" name="title" required
                   class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none">
          </div>
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
              <input [(ngModel)]="form.fullName" name="fullName"
                     class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none">
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">Email</label>
              <input type="email" [(ngModel)]="form.email" name="email"
                     class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none">
            </div>
          </div>
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">Phone</label>
              <input [(ngModel)]="form.phone" name="phone"
                     class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none">
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">Location</label>
              <input [(ngModel)]="form.location" name="location"
                     class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none">
            </div>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Professional Summary</label>
            <textarea [(ngModel)]="form.summary" name="summary" rows="4"
                      class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none"></textarea>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Work Experience (JSON or plain text)</label>
            <textarea [(ngModel)]="form.workExperience" name="workExperience" rows="6"
                      placeholder='[{"company":"Acme","position":"Engineer","startDate":"2020","endDate":"2024","description":"..."}]'
                      class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none font-mono text-sm"></textarea>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Education</label>
            <textarea [(ngModel)]="form.education" name="education" rows="4"
                      class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none"></textarea>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Skills</label>
            <textarea [(ngModel)]="form.skills" name="skills" rows="3"
                      placeholder="Java, Spring Boot, Angular, PostgreSQL"
                      class="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-indigo-500 outline-none"></textarea>
          </div>
          <button (click)="saveResume()" [disabled]="saving"
                  class="w-full bg-indigo-600 text-white py-3 rounded-lg font-medium hover:bg-indigo-700 transition-colors disabled:opacity-50">
            {{ saving ? 'Saving...' : 'Save Resume' }}
          </button>
        </div>
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h2 class="text-lg font-semibold text-gray-900 mb-4">Live Preview</h2>
          @if (form.fullName || form.summary) {
            <div class="prose max-w-none">
              @if (form.fullName) {
                <h3 class="text-xl font-bold text-gray-900">{{ form.fullName }}</h3>
              }
              @if (form.email || form.phone) {
                <p class="text-sm text-gray-500">{{ form.email }}{{ form.email && form.phone ? ' | ' : '' }}{{ form.phone }}</p>
              }
              @if (form.summary) {
                <div class="mt-4">
                  <h4 class="font-semibold text-gray-700 text-sm uppercase tracking-wide">Summary</h4>
                  <p class="text-gray-600 text-sm mt-1">{{ form.summary }}</p>
                </div>
              }
              @if (form.skills) {
                <div class="mt-4">
                  <h4 class="font-semibold text-gray-700 text-sm uppercase tracking-wide">Skills</h4>
                  <p class="text-gray-600 text-sm mt-1">{{ form.skills }}</p>
                </div>
              }
            </div>
          } @else {
            <div class="text-center py-12 text-gray-400">
              <p class="text-lg">📄</p>
              <p>Fill in details to see preview</p>
            </div>
          }
        </div>
      </div>
    </div>
  `,
})
export class ResumeEditorComponent implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  readonly apiUrl = environment.apiUrl;
  resumeId: string | null = null;
  isNew = true;
  saving = false;

  form: any = {
    title: '',
    fullName: '',
    email: '',
    phone: '',
    location: '',
    summary: '',
    workExperience: '',
    education: '',
    skills: '',
    certifications: '',
    templateId: 'modern',
  };

  ngOnInit(): void {
    this.resumeId = this.route.snapshot.paramMap.get('id');
    if (this.resumeId && this.resumeId !== 'new') {
      this.isNew = false;
      this.api.get<Resume>(`/resumes/${this.resumeId}`).subscribe(res => {
        const r = res.data;
        this.form = {
          title: r.title,
          fullName: r.fullName || '',
          email: r.email || '',
          phone: r.phone || '',
          location: r.location || '',
          summary: r.summary || '',
          workExperience: r.workExperience || '',
          education: r.education || '',
          skills: r.skills || '',
          certifications: r.certifications || '',
          templateId: r.templateId || 'modern',
        };
      });
    }
  }

  saveResume(): void {
    this.saving = true;
    const request = this.api.post<Resume>('/resumes', this.form);
    request.subscribe({
      next: (res) => {
        this.router.navigate(['/builder', res.data.id]);
      },
      error: () => this.saving = false,
      complete: () => this.saving = false,
    });
  }
}

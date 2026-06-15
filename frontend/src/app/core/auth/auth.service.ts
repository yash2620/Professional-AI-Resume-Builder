import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface AuthResponse {
  success: boolean;
  data: {
    token: string;
    type: string;
    expiresIn: number;
    userId: string;
    email: string;
    name: string;
  };
}

export interface User {
  id: string;
  email: string;
  name: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly API = `${environment.apiUrl}/auth`;
  readonly currentUser = signal<User | null>(null);
  readonly isAuthenticated = signal(false);

  constructor(private http: HttpClient, private router: Router) {
    this.loadUser();
  }

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API}/login`, { email, password })
      .pipe(tap(res => this.handleAuth(res)));
  }

  register(name: string, email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API}/register`, { name, email, password })
      .pipe(tap(res => this.handleAuth(res)));
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('userName');
    this.currentUser.set(null);
    this.isAuthenticated.set(false);
    this.router.navigate(['/auth/login']);
  }

  private handleAuth(res: AuthResponse): void {
    const d = res.data;
    localStorage.setItem('token', d.token);
    localStorage.setItem('userId', d.userId);
    localStorage.setItem('userEmail', d.email);
    localStorage.setItem('userName', d.name);
    this.currentUser.set({ id: d.userId, email: d.email, name: d.name });
    this.isAuthenticated.set(true);
  }

  private loadUser(): void {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    const email = localStorage.getItem('userEmail');
    const name = localStorage.getItem('userName');
    if (token && userId) {
      this.currentUser.set({ id: userId, email: email || '', name: name || '' });
      this.isAuthenticated.set(true);
    }
  }
}

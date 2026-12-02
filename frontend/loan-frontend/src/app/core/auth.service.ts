import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, switchMap, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { RegisterRequest } from '../models/register-request';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface UserResponse {
  id: number;
  username: string;
  role: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/auth`;

  currentUser = signal<UserResponse | null>(null);
  isLoggedIn = computed(() => this.currentUser() !== null);

  /** Hits /auth/csrf so Spring sets the XSRF-TOKEN cookie */
  private ensureCsrf(): Observable<unknown> {
    return this.http.get(`${this.base}/csrf`);
  }

  login(credentials: LoginRequest): Observable<UserResponse> {
    return this.ensureCsrf().pipe(
      switchMap(() => this.http.post<void>(`${this.base}/login`, credentials)),
      // CSRF token may rotate after authentication, so refresh it
      switchMap(() => this.ensureCsrf()),
      switchMap(() => this.loadCurrentUser())
    );
  }

  register(request: RegisterRequest): Observable<void> {
    return this.ensureCsrf().pipe(
      switchMap(() => this.http.post<void>(`${this.base}/register`, request))
    );
  }

  loadCurrentUser(): Observable<UserResponse> {
    return this.http
      .get<UserResponse>(`${this.base}/me`)
      .pipe(tap(user => this.currentUser.set(user)));
  }

  logout(): Observable<void> {
    return this.http
      .post<void>(`${this.base}/logout`, {})
      .pipe(tap(() => this.currentUser.set(null)));
  }

  hasRole(role: string): boolean {
    return this.currentUser()?.role === role;
  }
}
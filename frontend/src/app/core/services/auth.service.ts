import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { RegisterRequest } from '../models/auth';
import { User } from '../models/user';
import { environment } from '../../../environments/environment';

import {
  LoginRequest,
  LoginResponse,
  UserRole
} from '../models/auth';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;
  private readonly storageKey = 'ecouni_session';


  register(data: RegisterRequest): Observable<User> {

  return this.http.post<User>(
    `${environment.apiUrl}/auth/register`,
    data
  );

}

  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(
      `${this.apiUrl}/auth/login`,
      credentials
    ).pipe(
      tap(response => {
        if (typeof window !== 'undefined') {
          sessionStorage.setItem(
            this.storageKey,
            JSON.stringify(response)
          );
        }
      })
    );
  }

  getSession(): LoginResponse | null {
    if (typeof window === 'undefined') {
      return null;
    }

    const session = sessionStorage.getItem(this.storageKey);

    if (!session) {
      return null;
    }

    try {
      return JSON.parse(session) as LoginResponse;
    } catch {
      return null;
    }
  }

  getToken(): string | null {
    return this.getSession()?.token ?? null;
  }

  getRole(): UserRole | null {
    return this.getSession()?.role ?? null;
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  logout(): void {
    if (typeof window !== 'undefined') {
      sessionStorage.removeItem(this.storageKey);
    }
  }
}
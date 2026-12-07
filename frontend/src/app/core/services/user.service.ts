import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { User, UserUpdateRequest } from '../models/user';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiUrl}/users`;

  getAll(): Observable<User[]> {
    return this.http.get<User[]>(this.apiUrl);
  }

  getById(id: number): Observable<User> {
    return this.http.get<User>(
      `${this.apiUrl}/${id}`
    );
  }

  getMe(): Observable<User> {
    return this.http.get<User>(
      `${this.apiUrl}/me`
    );
  }

  update(
    id: number,
    user: UserUpdateRequest
  ): Observable<unknown> {

    return this.http.put<unknown>(
      `${this.apiUrl}/${id}`,
      user
    );
  }

  deactivate(id: number): Observable<unknown> {

    return this.http.delete<unknown>(
      `${this.apiUrl}/${id}`
    );
  }
}
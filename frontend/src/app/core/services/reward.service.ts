import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Reward,
  RewardRequest
} from '../models/reward';

import {
  environment
} from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class RewardService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiUrl}/rewards`;

  getAll(): Observable<Reward[]> {
    return this.http.get<Reward[]>(this.apiUrl);
  }

  create(reward: RewardRequest): Observable<Reward> {
    return this.http.post<Reward>(
      this.apiUrl,
      reward
    );
  }

  update(
    id: number,
    reward: RewardRequest
  ): Observable<unknown> {

    return this.http.put<unknown>(
      `${this.apiUrl}/${id}`,
      reward
    );
  }

  deactivate(id: number): Observable<unknown> {

    return this.http.delete<unknown>(
      `${this.apiUrl}/${id}`
    );
  }
}
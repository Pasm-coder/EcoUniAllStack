import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  EducationalContent,
  EducationalContentRequest
} from '../models/educational-content';

import {
  environment
} from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class EducationalContentService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiUrl}/educational-content`;

  getAll(): Observable<EducationalContent[]> {
    return this.http.get<EducationalContent[]>(
      this.apiUrl
    );
  }

  getByMaterial(
    materialId: number
  ): Observable<EducationalContent[]> {

    return this.http.get<EducationalContent[]>(
      `${this.apiUrl}/material/${materialId}`
    );
  }

  create(
    content: EducationalContentRequest
  ): Observable<unknown> {

    return this.http.post<unknown>(
      this.apiUrl,
      content
    );
  }

  update(
    id: number,
    content: EducationalContentRequest
  ): Observable<unknown> {

    return this.http.put<unknown>(
      `${this.apiUrl}/${id}`,
      content
    );
  }

  deactivate(id: number): Observable<unknown> {

    return this.http.delete<unknown>(
      `${this.apiUrl}/${id}`
    );
  }
}
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Material,
  MaterialRequest
} from '../models/material';

import {
  environment
} from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class MaterialService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiUrl}/materials`;

  getAll(): Observable<Material[]> {
    return this.http.get<Material[]>(this.apiUrl);
  }

  create(material: MaterialRequest): Observable<unknown> {
    return this.http.post<unknown>(
      this.apiUrl,
      material
    );
  }

  update(
    id: number,
    material: MaterialRequest
  ): Observable<unknown> {

    return this.http.put<unknown>(
      `${this.apiUrl}/${id}`,
      material
    );
  }

  deactivate(id: number): Observable<unknown> {
    return this.http.delete<unknown>(
      `${this.apiUrl}/${id}`
    );
  }
}
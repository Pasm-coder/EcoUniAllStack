import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  CollectionRequest,
  CollectionRequestCreate,
  RequestMaterialDetail,
  RequestStatusUpdate
} from '../models/collection-request';

import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CollectionRequestService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = `${environment.apiUrl}/collection-requests`;

  // USER
  create(request: CollectionRequestCreate): Observable<CollectionRequest> {
    return this.http.post<CollectionRequest>(this.apiUrl, request);
  }

  getMine(): Observable<CollectionRequest[]> {
    return this.http.get<CollectionRequest[]>(`${this.apiUrl}/mine`);
  }

  /** Responde 204 (sin cuerpo). */
  cancel(id: number): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/${id}/cancel`, null);
  }

  // COMPANY
  getReceived(): Observable<CollectionRequest[]> {
    return this.http.get<CollectionRequest[]>(`${this.apiUrl}/received`);
  }

  updateStatus(
    id: number,
    update: RequestStatusUpdate
  ): Observable<CollectionRequest> {
    return this.http.patch<CollectionRequest>(
      `${this.apiUrl}/${id}/status`,
      update
    );
  }

  // Ambos
  getById(id: number): Observable<CollectionRequest> {
    return this.http.get<CollectionRequest>(`${this.apiUrl}/${id}`);
  }

  getMaterials(id: number): Observable<RequestMaterialDetail[]> {
    return this.http.get<RequestMaterialDetail[]>(
      `${this.apiUrl}/${id}/materials`
    );
  }
}
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  CollectionPoint,
  CollectionPointRequest,
  NearbyPoint
} from '../models/collection-point';

import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CollectionPointService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = `${environment.apiUrl}/collection-points`;

  getAll(): Observable<CollectionPoint[]> {
    return this.http.get<CollectionPoint[]>(this.apiUrl);
  }

  getById(id: number): Observable<CollectionPoint> {
    return this.http.get<CollectionPoint>(`${this.apiUrl}/${id}`);
  }

  getByCompany(companyId: number): Observable<CollectionPoint[]> {
    return this.http.get<CollectionPoint[]>(
      `${this.apiUrl}/company/${companyId}`
    );
  }

  getNearby(
    latitude: number,
    longitude: number,
    radiusKm: number
  ): Observable<NearbyPoint[]> {

    const params = new HttpParams()
      .set('latitude', latitude)
      .set('longitude', longitude)
      .set('radiusKm', radiusKm);

    return this.http.get<NearbyPoint[]>(`${this.apiUrl}/nearby`, { params });
  }

  // Solo COMPANY

  create(point: CollectionPointRequest): Observable<CollectionPoint> {
    return this.http.post<CollectionPoint>(this.apiUrl, point);
  }

  update(id: number, point: CollectionPointRequest): Observable<CollectionPoint> {
    return this.http.put<CollectionPoint>(`${this.apiUrl}/${id}`, point);
  }

  /** El backend responde 204 (sin cuerpo): es una desactivación lógica. */
  deactivate(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
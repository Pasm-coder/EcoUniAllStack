import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Delivery,
  DeliveryPreview,
  DeliveryRequest,
  DeliverySummary
} from '../models/delivery';

import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class DeliveryService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = `${environment.apiUrl}/deliveries`;

  // COMPANY
  preview(request: DeliveryRequest): Observable<DeliveryPreview> {
    return this.http.post<DeliveryPreview>(`${this.apiUrl}/preview`, request);
  }

  create(request: DeliveryRequest): Observable<Delivery> {
    return this.http.post<Delivery>(this.apiUrl, request);
  }

  getByCompany(): Observable<Delivery[]> {
    return this.http.get<Delivery[]>(`${this.apiUrl}/company`);
  }

  // USER
  getMine(): Observable<Delivery[]> {
    return this.http.get<Delivery[]>(`${this.apiUrl}/mine`);
  }

  // Ambos
  getDetails(id: number): Observable<DeliverySummary> {
    return this.http.get<DeliverySummary>(`${this.apiUrl}/${id}/details`);
  }
}
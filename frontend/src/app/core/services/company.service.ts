import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Company,
  CompanyValidationRequest,
  CompanyRequest,
} from '../models/company';

import { Material } from '../models/material';

import {
  environment
} from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CompanyService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiUrl}/companies`;

  getAll(): Observable<Company[]> {
    return this.http.get<Company[]>(this.apiUrl);
  }

  getPending(): Observable<Company[]> {
    return this.http.get<Company[]>(
      `${this.apiUrl}/pending`
    );
  }

  getById(id: number): Observable<Company> {
    return this.http.get<Company>(
      `${this.apiUrl}/${id}`
    );
  }

  validate(
    id: number,
    request: CompanyValidationRequest
  ): Observable<unknown> {

    return this.http.patch<unknown>(
      `${this.apiUrl}/${id}/validation`,
      request
    );
  }

  deactivate(id: number): Observable<unknown> {
    return this.http.delete<unknown>(
      `${this.apiUrl}/${id}`
    );
  }

  getByMaterial(materialId: number): Observable<Company[]> {
    return this.http.get<Company[]>(
      `${this.apiUrl}/material/${materialId}`
    );
  }

  getMaterials(companyId: number): Observable<Material[]> {
    return this.http.get<Material[]>(`${this.apiUrl}/${companyId}/materials`);
  }

  getMine(): Observable<Company> {
    return this.http.get<Company>(`${this.apiUrl}/me`);
  }
  create(company: CompanyRequest): Observable<Company> {
    return this.http.post<Company>(this.apiUrl, company);
  }
}


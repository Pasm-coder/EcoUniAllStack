import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import { Redemption, RedemptionRequest } from '../models/redemption';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class RedemptionService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = `${environment.apiUrl}/redemptions`;

  redeem(request: RedemptionRequest): Observable<Redemption> {
    return this.http.post<Redemption>(this.apiUrl, request);
  }

  /** Acepta un número directo o un objeto { balance }. Ajusta aquí si la respuesta real es otra. */
  getBalance(): Observable<number> {
    return this.http
      .get<number | { balance: number }>(`${this.apiUrl}/balance`)
      .pipe(
        map(response =>
          typeof response === 'number' ? response : response.balance
        )
      );
  }

  getMine(): Observable<Redemption[]> {
    return this.http.get<Redemption[]>(`${this.apiUrl}/mine`);
  }
}
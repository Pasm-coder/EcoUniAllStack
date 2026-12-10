import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { History } from '../models/history';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class HistoryService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = `${environment.apiUrl}/history`;

  getMine(): Observable<History> {
    return this.http.get<History>(`${this.apiUrl}/mine`);
  }
}
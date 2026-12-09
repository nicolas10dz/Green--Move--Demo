import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Tariff } from '../models/tariff.model';

@Injectable({ providedIn: 'root' })
export class TariffService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/tarifas`;

  getAll() {
    return this.http.get<Tariff[]>(this.baseUrl);
  }

  getActive() {
    return this.http.get<Tariff>(`${this.baseUrl}/activa`);
  }

  create(payload: Tariff) {
    return this.http.post<Tariff>(this.baseUrl, payload);
  }

  update(id: number, payload: Tariff) {
    return this.http.put<Tariff>(`${this.baseUrl}/${id}`, payload);
  }
}
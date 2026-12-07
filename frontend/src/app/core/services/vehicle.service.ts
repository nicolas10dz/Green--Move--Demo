import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Vehicle } from '../models/vehicle.model';

@Injectable({ providedIn: 'root' })
export class VehicleService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/vehiculos`;

  getAll() {
    return this.http.get<Vehicle[]>(this.baseUrl);
  }

  create(payload: Vehicle) {
    return this.http.post<Vehicle>(this.baseUrl, payload);
  }

  update(id: number, payload: Vehicle) {
    return this.http.put<Vehicle>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number) {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
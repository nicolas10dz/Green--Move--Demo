import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import {
  CreateTripRequest,
  FinishTripRequest,
  RateTripRequest,
  Trip,
} from '../models/trip.model';

@Injectable({ providedIn: 'root' })
export class TripService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/viajes`;

  getAll() {
    return this.http.get<Trip[]>(this.baseUrl);
  }

  getById(id: number) {
    return this.http.get<Trip>(`${this.baseUrl}/${id}`);
  }

  create(payload: CreateTripRequest) {
    return this.http.post<Trip>(this.baseUrl, payload);
  }

  accept(id: number, idConductor: number, idVehiculo?: number) {
    return this.http.put<Trip>(`${this.baseUrl}/${id}/aceptar`, {
      idConductor,
      idVehiculo,
    });
  }

  start(id: number) {
    return this.http.put<Trip>(`${this.baseUrl}/${id}/iniciar`, {});
  }

  finish(id: number, payload: FinishTripRequest) {
    return this.http.put<Trip>(`${this.baseUrl}/${id}/finalizar`, payload);
  }

  cancel(id: number) {
    return this.http.put<Trip>(`${this.baseUrl}/${id}/cancelar`, {});
  }

  rate(id: number, payload: RateTripRequest) {
    return this.http.post<Trip>(`${this.baseUrl}/${id}/calificar`, payload);
  }
}
import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Payment } from '../models/payment.model';

@Injectable({ providedIn: 'root' })
export class PaymentService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/pagos`;

  getAll() {
    return this.http.get<Payment[]>(this.baseUrl);
  }

  create(payload: Payment) {
    return this.http.post<Payment>(this.baseUrl, payload);
  }
}
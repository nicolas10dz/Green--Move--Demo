import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import { SystemMetrics } from '../models/metric.model';

@Injectable({ providedIn: 'root' })
export class MetricService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/metricas`;

  getSummary() {
    return this.http.get<SystemMetrics>(this.baseUrl);
  }
}
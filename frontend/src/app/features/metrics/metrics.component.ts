import { Component, OnInit, inject, signal } from '@angular/core';
import { KeyValuePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { SystemMetrics } from '../../core/models/metric.model';
import { MetricService } from '../../core/services/metric.service';

@Component({
  selector: 'app-metrics',
  standalone: true,
  imports: [RouterLink, KeyValuePipe],
  template: `
    <div class="page-shell">
      <header class="page-header">
        <div>
          <a routerLink="/home" class="back-link">← Volver al inicio</a>
          <h2>Métricas del Sistema</h2>
        </div>
        <button (click)="loadMetrics()">Actualizar</button>
      </header>

      @if (metrics(); as m) {
        <div class="kpis-grid">
          <div class="kpi-card">
            <span>Ingresos totales</span>
            <strong>\${{ m.ingresosTotales }}</strong>
          </div>
          <div class="kpi-card">
            <span>Calificación promedio</span>
            <strong>{{ m.calificacionPromedio }} ★</strong>
          </div>
        </div>

        <section class="card">
          <h3>Viajes por estado</h3>
          <div class="status-list">
            @for (item of m.viajesPorEstado | keyvalue; track item.key) {
              <div class="status-row">
                <span>{{ item.key }}</span>
                <strong>{{ item.value }}</strong>
              </div>
            }
          </div>
        </section>
      } @else {
        <p class="empty">Cargando métricas...</p>
      }
    </div>
  `,
  styles: [`
    .page-shell { max-width: 900px; margin: 0 auto; padding: 1.5rem; }
    .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; }
    .back-link { color: #2e7d32; text-decoration: none; font-size: 0.9rem; font-weight: 600; }
    h2 { margin: 0.25rem 0 0; color: #1b5e20; }
    button { background: #2e7d32; color: #fff; border: none; padding: 0.55rem 0.95rem; border-radius: 6px; cursor: pointer; font-weight: 600; }
    .kpis-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 1rem; margin-bottom: 1rem; }
    .kpi-card { background: #fff; padding: 1.25rem; border-radius: 10px; border: 1px solid #e5ebe6; display: flex; flex-direction: column; gap: 0.35rem; }
    .kpi-card span { color: #666; font-size: 0.9rem; }
    .kpi-card strong { color: #1b5e20; font-size: 1.6rem; }
    .card { background: #fff; padding: 1.25rem; border-radius: 10px; border: 1px solid #e5ebe6; }
    .status-list { display: flex; flex-direction: column; gap: 0.5rem; margin-top: 0.75rem; }
    .status-row { display: flex; justify-content: space-between; padding: 0.65rem; border-bottom: 1px solid #f0f0f0; }
    .empty { color: #666; }
  `],
})
export class MetricsComponent implements OnInit {
  private readonly metricService = inject(MetricService);
  metrics = signal<SystemMetrics | null>(null);

  ngOnInit(): void {
    this.loadMetrics();
  }

  loadMetrics(): void {
    this.metricService.getSummary().subscribe({
      next: (data) => this.metrics.set(data),
    });
  }
}
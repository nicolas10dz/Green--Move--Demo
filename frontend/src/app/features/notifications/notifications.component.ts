import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Trip } from '../../core/models/trip.model';
import { TripService } from '../../core/services/trip.service';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="page-shell">
      <header class="page-header">
        <div>
          <a routerLink="/home" class="back-link">← Volver al inicio</a>
          <h2>Notificaciones de Correo</h2>
        </div>
        <button (click)="refresh()">Actualizar</button>
      </header>

      <section class="card">
        <h3>Avisos recientes de viajes</h3>
        @if (items().length === 0) {
          <p class="empty">No hay notificaciones registradas todavía.</p>
        } @else {
          <div class="list">
            @for (trip of items(); track trip.id) {
              <div class="row">
                <strong>Viaje #{{ trip.id }} ({{ trip.estado }})</strong>
                <p>
                  {{
                    trip.notificacionCorreo ||
                      'Notificación programada vía trabajador de correo para ' +
                        trip.origen +
                        ' → ' +
                        trip.destino
                  }}
                </p>
              </div>
            }
          </div>
        }
      </section>
    </div>
  `,
  styles: [`
    .page-shell { max-width: 900px; margin: 0 auto; padding: 1.5rem; }
    .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; }
    .back-link { color: #2e7d32; text-decoration: none; font-size: 0.9rem; font-weight: 600; }
    h2 { margin: 0.25rem 0 0; color: #1b5e20; }
    button { background: #2e7d32; color: #fff; border: none; padding: 0.55rem 0.95rem; border-radius: 6px; cursor: pointer; font-weight: 600; }
    .card { background: #fff; padding: 1.25rem; border-radius: 10px; border: 1px solid #e5ebe6; }
    .list { display: flex; flex-direction: column; gap: 0.65rem; margin-top: 0.75rem; }
    .row { padding: 0.75rem; border: 1px solid #eee; border-radius: 8px; }
    .row p { margin: 0.25rem 0 0; color: #444; font-size: 0.92rem; }
    .empty { color: #666; }
  `],
})
export class NotificationsComponent implements OnInit {
  private readonly tripService = inject(TripService);
  items = signal<Trip[]>([]);

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    this.tripService.getAll().subscribe({
      next: (trips) => this.items.set(trips),
    });
  }
}
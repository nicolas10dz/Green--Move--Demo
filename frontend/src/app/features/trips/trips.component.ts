import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Trip } from '../../core/models/trip.model';
import { AuthService } from '../../core/services/auth.service';
import { TripService } from '../../core/services/trip.service';

@Component({
  selector: 'app-trips',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div class="page-shell">
      <header class="page-header">
        <div>
          <a routerLink="/home" class="back-link">← Volver al inicio</a>
          <h2>Gestión de Viajes</h2>
        </div>
        <button class="btn-secondary" (click)="loadTrips()">Actualizar</button>
      </header>

      @if (auth.hasRole(['PASAJERO', 'ADMINISTRADOR'])) {
        <section class="card">
          <h3>Solicitar nuevo viaje</h3>
          <form class="inline-form" (ngSubmit)="createTrip()">
            <input
              name="origen"
              [(ngModel)]="origen"
              placeholder="Origen (ej. Parque Sucre)"
              required
            />
            <input
              name="destino"
              [(ngModel)]="destino"
              placeholder="Destino (ej. Universidad del Quindío)"
              required
            />
            <button type="submit" [disabled]="loading()">Solicitar</button>
          </form>
        </section>
      }

      @if (feedbackMsg()) {
        <p class="feedback">{{ feedbackMsg() }}</p>
      }

      <section class="card">
        <h3>Listado de viajes</h3>
        @if (trips().length === 0) {
          <p class="empty">No hay viajes registrados todavía.</p>
        } @else {
          <div class="trips-list">
            @for (trip of trips(); track trip.id) {
              <article class="trip-item">
                <div class="trip-info">
                  <strong>#{{ trip.id }} · {{ trip.origen }} → {{ trip.destino }}</strong>
                  <span>Estado: <b>{{ trip.estado }}</b> · Precio: \${{ trip.precio }}</span>
                  @if (trip.distanciaKm) {
                    <span>Distancia: {{ trip.distanciaKm }} km</span>
                  }
                </div>

                <div class="trip-actions">
                  @if (auth.hasRole(['CONDUCTOR', 'ADMINISTRADOR']) && trip.estado === 'solicitado') {
                    <button (click)="acceptTrip(trip.id)">Aceptar</button>
                  }

                  @if (auth.hasRole(['CONDUCTOR', 'ADMINISTRADOR']) && trip.estado === 'aceptado') {
                    <button (click)="startTrip(trip.id)">Iniciar</button>
                  }

                  @if (auth.hasRole(['CONDUCTOR', 'ADMINISTRADOR']) && trip.estado === 'en curso') {
                    <input
                      type="number"
                      min="0.1"
                      step="0.1"
                      [(ngModel)]="finishKm[trip.id]"
                      [name]="'km-' + trip.id"
                      placeholder="Km recorridos"
                      class="small-input"
                    />
                    <button (click)="finishTrip(trip.id)">Finalizar</button>
                  }

                  @if (trip.estado === 'solicitado' || trip.estado === 'aceptado') {
                    <button class="btn-danger" (click)="cancelTrip(trip.id)">Cancelar</button>
                  }

                  @if (auth.hasRole(['PASAJERO', 'ADMINISTRADOR']) && trip.estado === 'finalizado') {
                    <select [(ngModel)]="ratingValue[trip.id]" [name]="'rate-' + trip.id">
                      <option [ngValue]="5">5 ★</option>
                      <option [ngValue]="4">4 ★</option>
                      <option [ngValue]="3">3 ★</option>
                      <option [ngValue]="2">2 ★</option>
                      <option [ngValue]="1">1 ★</option>
                    </select>
                    <input
                      [(ngModel)]="ratingComment[trip.id]"
                      [name]="'comment-' + trip.id"
                      placeholder="Comentario"
                      class="small-input"
                    />
                    <button (click)="rateTrip(trip.id)">Calificar</button>
                  }
                </div>
              </article>
            }
          </div>
        }
      </section>
    </div>
  `,
  styles: [`
    .page-shell { max-width: 960px; margin: 0 auto; padding: 1.5rem; }
    .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; }
    .back-link { color: #2e7d32; text-decoration: none; font-size: 0.9rem; font-weight: 600; }
    h2 { margin: 0.25rem 0 0; color: #1b5e20; }
    .card { background: #fff; padding: 1.25rem; border-radius: 10px; border: 1px solid #e5ebe6; margin-bottom: 1rem; }
    .inline-form { display: flex; flex-wrap: wrap; gap: 0.75rem; margin-top: 0.75rem; }
    input, select { padding: 0.55rem 0.75rem; border: 1px solid #ccc; border-radius: 6px; }
    .small-input { width: 130px; }
    button { background: #2e7d32; color: #fff; border: none; padding: 0.55rem 0.95rem; border-radius: 6px; cursor: pointer; font-weight: 600; }
    .btn-secondary { background: #455a64; }
    .btn-danger { background: #c62828; }
    .feedback { background: #e8f5e9; color: #1b5e20; padding: 0.75rem; border-radius: 8px; }
    .trips-list { display: flex; flex-direction: column; gap: 0.75rem; }
    .trip-item { display: flex; flex-wrap: wrap; justify-content: space-between; gap: 0.75rem; padding: 0.9rem; border: 1px solid #eee; border-radius: 8px; }
    .trip-info { display: flex; flex-direction: column; gap: 0.25rem; }
    .trip-actions { display: flex; flex-wrap: wrap; align-items: center; gap: 0.5rem; }
    .empty { color: #666; }
  `],
})
export class TripsComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly tripService = inject(TripService);

  trips = signal<Trip[]>([]);
  loading = signal(false);
  feedbackMsg = signal('');

  origen = '';
  destino = '';
  finishKm: Record<number, number> = {};
  ratingValue: Record<number, number> = {};
  ratingComment: Record<number, string> = {};

  ngOnInit(): void {
    this.loadTrips();
  }

  loadTrips(): void {
    this.tripService.getAll().subscribe({
      next: (data) => this.trips.set(data),
      error: () => this.feedbackMsg.set('No se pudieron cargar los viajes.'),
    });
  }

  createTrip(): void {
    const user = this.auth.currentUser();
    if (!user || !this.origen.trim() || !this.destino.trim()) return;

    this.loading.set(true);
    this.tripService
      .create({
        origen: this.origen.trim(),
        destino: this.destino.trim(),
        idPasajero: user.id,
      })
      .subscribe({
        next: (created) => {
          this.loading.set(false);
          this.origen = '';
          this.destino = '';
          this.feedbackMsg.set(
            created.notificacionCorreo || 'Viaje solicitado correctamente.'
          );
          this.loadTrips();
        },
        error: () => {
          this.loading.set(false);
          this.feedbackMsg.set('Error al solicitar el viaje.');
        },
      });
  }

  acceptTrip(id: number): void {
    const user = this.auth.currentUser();
    if (!user) return;
    this.tripService.accept(id, user.id).subscribe({
      next: () => {
        this.feedbackMsg.set(`Viaje #${id} aceptado.`);
        this.loadTrips();
      },
    });
  }

  startTrip(id: number): void {
    this.tripService.start(id).subscribe({
      next: () => {
        this.feedbackMsg.set(`Viaje #${id} iniciado.`);
        this.loadTrips();
      },
    });
  }

  finishTrip(id: number): void {
    const distanciaKm = Number(this.finishKm[id] || 0);
    if (distanciaKm <= 0) {
      this.feedbackMsg.set('Ingresa una distancia válida en km para finalizar.');
      return;
    }
    this.tripService.finish(id, { distanciaKm }).subscribe({
      next: () => {
        this.feedbackMsg.set(`Viaje #${id} finalizado.`);
        this.loadTrips();
      },
    });
  }

  cancelTrip(id: number): void {
    this.tripService.cancel(id).subscribe({
      next: () => {
        this.feedbackMsg.set(`Viaje #${id} cancelado.`);
        this.loadTrips();
      },
    });
  }

  rateTrip(id: number): void {
    const calificacion = this.ratingValue[id] ?? 5;
    const comentario = this.ratingComment[id] ?? '';
    this.tripService.rate(id, { calificacion, comentario }).subscribe({
      next: () => {
        this.feedbackMsg.set(`Calificación enviada para el viaje #${id}.`);
        this.loadTrips();
      },
    });
  }
}
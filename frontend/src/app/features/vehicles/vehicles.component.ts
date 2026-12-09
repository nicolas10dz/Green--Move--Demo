import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Vehicle } from '../../core/models/vehicle.model';
import { AuthService } from '../../core/services/auth.service';
import { VehicleService } from '../../core/services/vehicle.service';

@Component({
  selector: 'app-vehicles',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div class="page-shell">
      <header class="page-header">
        <div>
          <a routerLink="/home" class="back-link">← Volver al inicio</a>
          <h2>Gestión de Vehículos</h2>
        </div>
      </header>

      <section class="card">
        <h3>Registrar vehículo</h3>
        <form class="inline-form" (ngSubmit)="createVehicle()">
          <input name="placa" [(ngModel)]="placa" placeholder="Placa (ABC123)" required />
          <input name="modelo" [(ngModel)]="modelo" placeholder="Modelo (ej. Nissan Leaf)" required />
          <input name="tipo" [(ngModel)]="tipo" placeholder="Tipo (Eléctrico / Híbrido)" required />
          <input
            name="capacidad"
            type="number"
            min="1"
            max="8"
            [(ngModel)]="capacidad"
            placeholder="Capacidad"
            required
          />
          <button type="submit">Guardar</button>
        </form>
      </section>

      @if (msg()) {
        <p class="feedback">{{ msg() }}</p>
      }

      <section class="card">
        <h3>Vehículos registrados</h3>
        @if (vehicles().length === 0) {
          <p class="empty">No hay vehículos registrados.</p>
        } @else {
          <div class="list">
            @for (v of vehicles(); track v.id) {
              <div class="row">
                <div>
                  <strong>{{ v.placa }} · {{ v.modelo }}</strong>
                  <span> · {{ v.tipo }} ({{ v.capacidad }} pasajeros)</span>
                </div>
                @if (v.id) {
                  <button class="btn-danger" (click)="deleteVehicle(v.id)">Eliminar</button>
                }
              </div>
            }
          </div>
        }
      </section>
    </div>
  `,
  styles: [`
    .page-shell { max-width: 900px; margin: 0 auto; padding: 1.5rem; }
    .page-header { margin-bottom: 1rem; }
    .back-link { color: #2e7d32; text-decoration: none; font-size: 0.9rem; font-weight: 600; }
    h2 { margin: 0.25rem 0 0; color: #1b5e20; }
    .card { background: #fff; padding: 1.25rem; border-radius: 10px; border: 1px solid #e5ebe6; margin-bottom: 1rem; }
    .inline-form { display: flex; flex-wrap: wrap; gap: 0.75rem; margin-top: 0.75rem; }
    input { padding: 0.55rem 0.75rem; border: 1px solid #ccc; border-radius: 6px; }
    button { background: #2e7d32; color: #fff; border: none; padding: 0.55rem 0.95rem; border-radius: 6px; cursor: pointer; font-weight: 600; }
    .btn-danger { background: #c62828; }
    .feedback { background: #e8f5e9; color: #1b5e20; padding: 0.75rem; border-radius: 8px; }
    .list { display: flex; flex-direction: column; gap: 0.65rem; }
    .row { display: flex; justify-content: space-between; align-items: center; padding: 0.75rem; border: 1px solid #eee; border-radius: 8px; }
    .empty { color: #666; }
  `],
})
export class VehiclesComponent implements OnInit {
  private readonly vehicleService = inject(VehicleService);
  private readonly auth = inject(AuthService);

  vehicles = signal<Vehicle[]>([]);
  msg = signal('');

  placa = '';
  modelo = '';
  tipo = 'Eléctrico';
  capacidad = 4;

  ngOnInit(): void {
    this.loadVehicles();
  }

  loadVehicles(): void {
    this.vehicleService.getAll().subscribe({
      next: (data) => this.vehicles.set(data),
    });
  }

  createVehicle(): void {
    if (!this.placa.trim() || !this.modelo.trim()) return;
    this.vehicleService
      .create({
        placa: this.placa.trim().toUpperCase(),
        modelo: this.modelo.trim(),
        tipo: this.tipo.trim(),
        capacidad: Number(this.capacidad),
        idConductor: this.auth.currentUser()?.id,
      })
      .subscribe({
        next: () => {
          this.placa = '';
          this.modelo = '';
          this.msg.set('Vehículo registrado correctamente.');
          this.loadVehicles();
        },
        error: () => this.msg.set('No se pudo registrar el vehículo.'),
      });
  }

  deleteVehicle(id: number): void {
    this.vehicleService.delete(id).subscribe({
      next: () => {
        this.msg.set('Vehículo eliminado.');
        this.loadVehicles();
      },
    });
  }
}
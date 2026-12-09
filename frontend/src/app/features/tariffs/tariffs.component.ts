import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Tariff } from '../../core/models/tariff.model';
import { TariffService } from '../../core/services/tariff.service';

@Component({
  selector: 'app-tariffs',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div class="page-shell">
      <header class="page-header">
        <div>
          <a routerLink="/home" class="back-link">← Volver al inicio</a>
          <h2>Configuración de Tarifas</h2>
        </div>
      </header>

      <section class="card">
        <h3>Nueva tarifa</h3>
        <form class="inline-form" (ngSubmit)="saveTariff()">
          <label>
            Tarifa base
            <input type="number" name="tarifaBase" [(ngModel)]="tarifaBase" required />
          </label>
          <label>
            Valor por km
            <input type="number" name="valorKm" [(ngModel)]="valorKm" required />
          </label>
          <label>
            Tarifa mínima
            <input type="number" name="tarifaMinima" [(ngModel)]="tarifaMinima" required />
          </label>
          <label class="checkbox-label">
            <input type="checkbox" name="activa" [(ngModel)]="activa" />
            Activa
          </label>
          <button type="submit">Guardar tarifa</button>
        </form>
      </section>

      @if (msg()) {
        <p class="feedback">{{ msg() }}</p>
      }

      <section class="card">
        <h3>Tarifas registradas</h3>
        @if (tariffs().length === 0) {
          <p class="empty">No hay tarifas configuradas.</p>
        } @else {
          <div class="list">
            @for (t of tariffs(); track t.id) {
              <div class="row">
                <div>
                  <strong>Tarifa #{{ t.id }}</strong> · Base: \${{ t.tarifaBase }} · Km: \${{ t.valorKm }} · Mínima: \${{ t.tarifaMinima }}
                </div>
                <span class="badge" [class.active]="t.activa">
                  {{ t.activa ? 'ACTIVA' : 'INACTIVA' }}
                </span>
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
    .inline-form { display: flex; flex-wrap: wrap; align-items: flex-end; gap: 0.9rem; margin-top: 0.75rem; }
    label { display: flex; flex-direction: column; gap: 0.3rem; font-size: 0.88rem; font-weight: 600; }
    .checkbox-label { flex-direction: row; align-items: center; padding-bottom: 0.5rem; }
    input[type='number'] { padding: 0.55rem 0.75rem; border: 1px solid #ccc; border-radius: 6px; width: 140px; }
    button { background: #2e7d32; color: #fff; border: none; padding: 0.6rem 1rem; border-radius: 6px; cursor: pointer; font-weight: 600; }
    .feedback { background: #e8f5e9; color: #1b5e20; padding: 0.75rem; border-radius: 8px; }
    .list { display: flex; flex-direction: column; gap: 0.65rem; }
    .row { display: flex; justify-content: space-between; align-items: center; padding: 0.75rem; border: 1px solid #eee; border-radius: 8px; }
    .badge { padding: 0.25rem 0.6rem; border-radius: 999px; font-size: 0.78rem; background: #eee; color: #555; font-weight: 700; }
    .badge.active { background: #c8e6c9; color: #1b5e20; }
    .empty { color: #666; }
  `],
})
export class TariffsComponent implements OnInit {
  private readonly tariffService = inject(TariffService);

  tariffs = signal<Tariff[]>([]);
  msg = signal('');

  tarifaBase = 3500;
  valorKm = 1200;
  tarifaMinima = 5000;
  activa = true;

  ngOnInit(): void {
    this.loadTariffs();
  }

  loadTariffs(): void {
    this.tariffService.getAll().subscribe({
      next: (data) => this.tariffs.set(data),
    });
  }

  saveTariff(): void {
    this.tariffService
      .create({
        tarifaBase: Number(this.tarifaBase),
        valorKm: Number(this.valorKm),
        tarifaMinima: Number(this.tarifaMinima),
        activa: this.activa,
      })
      .subscribe({
        next: () => {
          this.msg.set('Tarifa guardada correctamente.');
          this.loadTariffs();
        },
        error: () => this.msg.set('Error al guardar la tarifa.'),
      });
  }
}
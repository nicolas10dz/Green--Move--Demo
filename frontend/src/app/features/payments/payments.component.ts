import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Payment, PaymentMethod } from '../../core/models/payment.model';
import { PaymentService } from '../../core/services/payment.service';

@Component({
  selector: 'app-payments',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div class="page-shell">
      <header class="page-header">
        <div>
          <a routerLink="/home" class="back-link">← Volver al inicio</a>
          <h2>Pagos de Viajes</h2>
        </div>
      </header>

      <section class="card">
        <h3>Registrar pago</h3>
        <form class="inline-form" (ngSubmit)="createPayment()">
          <input
            type="number"
            name="idViaje"
            [(ngModel)]="idViaje"
            placeholder="ID del viaje"
            required
          />
          <input
            type="number"
            name="monto"
            [(ngModel)]="monto"
            placeholder="Monto ($)"
            required
          />
          <select name="metodoPago" [(ngModel)]="metodoPago">
            <option value="EFECTIVO">Efectivo</option>
            <option value="TARJETA">Tarjeta</option>
            <option value="NEQUI">Nequi</option>
            <option value="DAVIPLATA">Daviplata</option>
          </select>
          <button type="submit">Pagar</button>
        </form>
      </section>

      @if (msg()) {
        <p class="feedback">{{ msg() }}</p>
      }

      <section class="card">
        <h3>Historial de pagos</h3>
        @if (payments().length === 0) {
          <p class="empty">No hay pagos registrados todavía.</p>
        } @else {
          <div class="list">
            @for (p of payments(); track p.id ?? $index) {
              <div class="row">
                <div>
                  <strong>Viaje #{{ p.idViaje }}</strong> · Monto: \${{ p.monto }} · Método: {{ p.metodoPago }}
                  @if (p.notificacionCorreo) {
                    <div class="sub">{{ p.notificacionCorreo }}</div>
                  }
                </div>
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
    input, select { padding: 0.55rem 0.75rem; border: 1px solid #ccc; border-radius: 6px; }
    button { background: #2e7d32; color: #fff; border: none; padding: 0.6rem 1rem; border-radius: 6px; cursor: pointer; font-weight: 600; }
    .feedback { background: #e8f5e9; color: #1b5e20; padding: 0.75rem; border-radius: 8px; }
    .list { display: flex; flex-direction: column; gap: 0.65rem; }
    .row { padding: 0.75rem; border: 1px solid #eee; border-radius: 8px; }
    .sub { color: #2e7d32; font-size: 0.85rem; margin-top: 0.25rem; }
    .empty { color: #666; }
  `],
})
export class PaymentsComponent implements OnInit {
  private readonly paymentService = inject(PaymentService);

  payments = signal<Payment[]>([]);
  msg = signal('');

  idViaje = 1;
  monto = 8500;
  metodoPago: PaymentMethod = 'NEQUI';

  ngOnInit(): void {
    this.loadPayments();
  }

  loadPayments(): void {
    this.paymentService.getAll().subscribe({
      next: (data) => this.payments.set(data),
    });
  }

  createPayment(): void {
    this.paymentService
      .create({
        idViaje: Number(this.idViaje),
        monto: Number(this.monto),
        metodoPago: this.metodoPago,
      })
      .subscribe({
        next: (created) => {
          this.msg.set(
            created.notificacionCorreo || 'Pago registrado correctamente.'
          );
          this.loadPayments();
        },
        error: () => this.msg.set('No se pudo registrar el pago.'),
      });
  }
}
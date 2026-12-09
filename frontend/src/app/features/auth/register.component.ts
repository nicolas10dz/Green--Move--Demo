import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UserRole } from '../../core/models/user.model';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <section class="auth-container">
      <div class="auth-card">
        <h1>Crear cuenta</h1>
        <p class="subtitle">Únete a Green Move</p>

        <form (ngSubmit)="onSubmit()">
          <label for="nombre">Nombre completo</label>
          <input
            id="nombre"
            name="nombre"
            type="text"
            [(ngModel)]="nombre"
            required
            placeholder="Tu nombre"
          />

          <label for="email">Correo electrónico</label>
          <input
            id="email"
            name="email"
            type="email"
            [(ngModel)]="email"
            required
            placeholder="correo@ejemplo.com"
          />

          <label for="telefono">Teléfono</label>
          <input
            id="telefono"
            name="telefono"
            type="tel"
            [(ngModel)]="telefono"
            required
            placeholder="3001234567"
          />

          <label for="password">Contraseña</label>
          <input
            id="password"
            name="password"
            type="password"
            [(ngModel)]="password"
            required
            placeholder="Mínimo 6 caracteres"
          />

          <label for="rol">Rol</label>
          <select id="rol" name="rol" [(ngModel)]="rol">
            <option value="PASAJERO">Pasajero</option>
            <option value="CONDUCTOR">Conductor</option>
          </select>

          @if (errorMsg()) {
            <p class="error-msg">{{ errorMsg() }}</p>
          }

          <button type="submit" [disabled]="loading()">
            {{ loading() ? 'Registrando...' : 'Registrarse' }}
          </button>
        </form>

        <p class="footer-link">
          ¿Ya tienes cuenta? <a routerLink="/login">Inicia sesión</a>
        </p>
      </div>
    </section>
  `,
  styles: [`
    .auth-container {
      min-height: 100vh;
      display: grid;
      place-items: center;
      padding: 1.5rem;
      background: #f3f7f4;
    }
    .auth-card {
      width: 100%;
      max-width: 420px;
      background: #ffffff;
      padding: 2rem;
      border-radius: 12px;
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
    }
    h1 { margin: 0 0 0.25rem; color: #1b5e20; }
    .subtitle { margin: 0 0 1.5rem; color: #555; font-size: 0.92rem; }
    form { display: flex; flex-direction: column; gap: 0.75rem; }
    label { font-weight: 600; font-size: 0.9rem; }
    input, select {
      padding: 0.65rem 0.75rem;
      border: 1px solid #ccc;
      border-radius: 8px;
      font-size: 1rem;
      background: #fff;
    }
    button {
      margin-top: 0.5rem;
      padding: 0.75rem;
      border: none;
      border-radius: 8px;
      background: #2e7d32;
      color: #fff;
      font-weight: 600;
      cursor: pointer;
    }
    button:disabled { opacity: 0.65; cursor: not-allowed; }
    .error-msg { color: #c62828; font-size: 0.88rem; margin: 0; }
    .footer-link { margin-top: 1.25rem; text-align: center; font-size: 0.9rem; }
    a { color: #2e7d32; font-weight: 600; text-decoration: none; }
  `],
})
export class RegisterComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  nombre = '';
  email = '';
  telefono = '';
  password = '';
  rol: UserRole = 'PASAJERO';
  loading = signal(false);
  errorMsg = signal('');

  onSubmit(): void {
    this.errorMsg.set('');
    this.loading.set(true);

    this.authService
      .register({
        nombre: this.nombre.trim(),
        email: this.email.trim(),
        telefono: this.telefono.trim(),
        password: this.password,
        rol: this.rol,
      })
      .subscribe({
        next: () => {
          this.loading.set(false);
          this.router.navigate(['/login']);
        },
        error: (err) => {
          this.loading.set(false);
          this.errorMsg.set(
            err?.error?.message || 'No se pudo completar el registro.'
          );
        },
      });
  }
}
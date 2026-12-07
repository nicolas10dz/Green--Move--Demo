import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <section class="auth-container">
      <div class="auth-card">
        <h1>Green Move</h1>
        <p class="subtitle">Inicia sesión en tu cuenta de movilidad sostenible</p>

        <form (ngSubmit)="onSubmit()">
          <label for="email">Correo electrónico</label>
          <input
            id="email"
            name="email"
            type="email"
            [(ngModel)]="email"
            required
            placeholder="correo@ejemplo.com"
          />

          <label for="password">Contraseña</label>
          <input
            id="password"
            name="password"
            type="password"
            [(ngModel)]="password"
            required
            placeholder="••••••••"
          />

          @if (errorMsg()) {
            <p class="error-msg">{{ errorMsg() }}</p>
          }

          <button type="submit" [disabled]="loading()">
            {{ loading() ? 'Ingresando...' : 'Iniciar sesión' }}
          </button>
        </form>

        <p class="footer-link">
          ¿No tienes cuenta? <a routerLink="/register">Regístrate aquí</a>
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
      max-width: 400px;
      background: #ffffff;
      padding: 2rem;
      border-radius: 12px;
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
    }
    h1 { margin: 0 0 0.25rem; color: #1b5e20; }
    .subtitle { margin: 0 0 1.5rem; color: #555; font-size: 0.92rem; }
    form { display: flex; flex-direction: column; gap: 0.75rem; }
    label { font-weight: 600; font-size: 0.9rem; }
    input {
      padding: 0.65rem 0.75rem;
      border: 1px solid #ccc;
      border-radius: 8px;
      font-size: 1rem;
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
export class LoginComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  password = '';
  loading = signal(false);
  errorMsg = signal('');

  onSubmit(): void {
    this.errorMsg.set('');
    this.loading.set(true);

    this.authService
      .login({ email: this.email.trim(), password: this.password })
      .subscribe({
        next: () => {
          this.loading.set(false);
          this.router.navigate(['/home']);
        },
        error: (err) => {
          this.loading.set(false);
          this.errorMsg.set(
            err?.error?.message || 'Credenciales inválidas o error de conexión.'
          );
        },
      });
  }
}
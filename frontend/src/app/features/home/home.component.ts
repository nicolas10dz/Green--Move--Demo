import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { AiChatComponent } from '../ai-chat/ai-chat.component';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink, AiChatComponent],
  template: `
    <div class="home-shell">
      <header class="topbar">
        <div>
          <h2>Green Move</h2>
          @if (auth.currentUser(); as user) {
            <span class="user-badge">{{ user.nombre }} · {{ user.rol }}</span>
          }
        </div>
        <button class="btn-logout" (click)="auth.logout()">Cerrar sesión</button>
      </header>

      <main class="content">
        <h3>Panel principal</h3>
        <p class="desc">Selecciona el módulo con el que deseas trabajar:</p>

        <div class="cards-grid">
          <a routerLink="/trips" class="nav-card">
            <strong>Viajes</strong>
            <span>Solicitar, gestionar o calificar viajes</span>
          </a>

          @if (auth.hasRole(['CONDUCTOR', 'ADMINISTRADOR'])) {
            <a routerLink="/vehicles" class="nav-card">
              <strong>Vehículos</strong>
              <span>Registrar y administrar vehículos</span>
            </a>
          }

          @if (auth.hasRole(['ADMINISTRADOR'])) {
            <a routerLink="/tariffs" class="nav-card">
              <strong>Tarifas</strong>
              <span>Configurar tarifas activas del sistema</span>
            </a>

            <a routerLink="/metrics" class="nav-card">
              <strong>Métricas</strong>
              <span>Ver viajes, ingresos y calificación promedio</span>
            </a>
          }

          @if (auth.hasRole(['PASAJERO', 'ADMINISTRADOR'])) {
            <a routerLink="/payments" class="nav-card">
              <strong>Pagos</strong>
              <span>Realizar y consultar pagos de viajes</span>
            </a>
          }

          <a routerLink="/notifications" class="nav-card">
            <strong>Notificaciones</strong>
            <span>Estado de avisos por correo</span>
          </a>

          <a routerLink="/ai-chat" class="nav-card highlight">
            <strong>Asistente IA</strong>
            <span>Consultar tarifas, viajes y métricas</span>
          </a>
        </div>

        <section class="assistant-section" aria-label="Asistente de Green Move">
          <app-ai-chat [embedded]="true" />
        </section>
      </main>
    </div>
  `,
  styles: [`
    .home-shell { min-height: 100vh; background: #f6f8f6; }
    .topbar {
      background: #1b5e20;
      color: #fff;
      padding: 1rem 1.5rem;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    .topbar h2 { margin: 0; font-size: 1.25rem; }
    .user-badge { font-size: 0.85rem; opacity: 0.9; }
    .btn-logout {
      background: rgba(255, 255, 255, 0.16);
      color: #fff;
      border: 1px solid rgba(255, 255, 255, 0.35);
      padding: 0.45rem 0.9rem;
      border-radius: 6px;
      cursor: pointer;
    }
    .content { max-width: 960px; margin: 0 auto; padding: 2rem 1.5rem; }
    .desc { color: #555; margin-top: 0.25rem; }
    .cards-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
      gap: 1rem;
      margin-top: 1.25rem;
    }
    .nav-card {
      background: #fff;
      padding: 1.25rem;
      border-radius: 10px;
      text-decoration: none;
      color: #222;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
      display: flex;
      flex-direction: column;
      gap: 0.35rem;
      border: 1px solid #e5ebe6;
    }
    .nav-card strong { color: #1b5e20; font-size: 1.05rem; }
    .nav-card span { color: #666; font-size: 0.88rem; }
    .nav-card.highlight { border-color: #2e7d32; background: #f1f8f2; }
    .assistant-section { margin-top: 1.75rem; }
  `],
})
export class HomeComponent {
  readonly auth = inject(AuthService);
}
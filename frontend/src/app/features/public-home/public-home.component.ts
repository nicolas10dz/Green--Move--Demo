import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-public-home',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="landing-shell">
      <header class="landing-nav">
        <a class="landing-brand" routerLink="/" aria-label="Green Move, inicio">
          <img src="/assets/green-move-logo.png" alt="" />
          <span>Green <strong>Move</strong></span>
        </a>

        <nav class="landing-links" aria-label="Navegación principal">
          <a href="#como-funciona">Cómo funciona</a>
          <a href="#movilidad">Movilidad sostenible</a>
        </nav>

        <div class="landing-account">
          <a class="landing-login" routerLink="/login">Iniciar sesión</a>
          <a class="landing-register" routerLink="/register">Registrarse</a>
        </div>
      </header>

      <main id="main">
        <section class="landing-hero">
          <div class="landing-copy">
            <p class="landing-eyebrow">
              <span></span>
              Muévete mejor, muévete consciente
            </p>
            <h1>Tu ciudad.<br /><span>Un viaje más verde.</span></h1>
            <p class="landing-intro">
              Green Move conecta a pasajeros y conductores para hacer más sencillo
              cada trayecto, desde la solicitud hasta la llegada.
            </p>

            <div class="landing-cta">
              <a class="landing-primary" routerLink="/login">
                Solicitar un viaje
                <span aria-hidden="true">→</span>
              </a>
              <a class="landing-secondary" routerLink="/register">Crear una cuenta</a>
            </div>

            <p class="landing-driver-note">
              ¿Quieres conducir? Regístrate y selecciona el rol Conductor.
            </p>
          </div>

          <div class="landing-visual">
            <img
              src="/assets/green-move-road.webp"
              alt="Vehículo en un trayecto urbano"
            />
            <div class="landing-visual-caption">
              <span class="landing-caption-mark" aria-hidden="true">↗</span>
              <span>
                <strong>Tu próximo viaje empieza aquí</strong>
                <small>Inicia sesión para solicitarlo y consultar su estado</small>
              </span>
            </div>
          </div>
        </section>

        <section class="landing-steps" id="como-funciona">
          <div class="landing-section-heading">
            <p class="landing-eyebrow">Una experiencia simple</p>
            <h2>Muévete con claridad en cada etapa.</h2>
          </div>

          <div class="landing-step-grid">
            <article class="landing-step">
              <span class="landing-step-number">01</span>
              <h3>Solicita</h3>
              <p>Indica tu origen y destino desde tu cuenta de pasajero.</p>
            </article>
            <article class="landing-step">
              <span class="landing-step-number">02</span>
              <h3>Sigue el viaje</h3>
              <p>Consulta el estado del viaje mientras avanza por sus etapas.</p>
            </article>
            <article class="landing-step">
              <span class="landing-step-number">03</span>
              <h3>Finaliza</h3>
              <p>Al terminar, podrás calificar el servicio y registrar el pago.</p>
            </article>
          </div>
        </section>

        <section class="landing-bottom" id="movilidad">
          <div>
            <p class="landing-eyebrow">Green Move</p>
            <h2>El siguiente paso es tuyo.</h2>
          </div>
          <div class="landing-bottom-actions">
            <a class="landing-secondary" routerLink="/login">Ya tengo una cuenta</a>
            <a class="landing-primary" routerLink="/register">Registrarme</a>
          </div>
        </section>
      </main>

      <footer class="landing-footer">
        <a class="landing-brand" routerLink="/" aria-label="Green Move, inicio">
          <img src="/assets/green-move-logo.png" alt="" />
          <span>Green <strong>Move</strong></span>
        </a>
        <span>Movilidad sostenible, conectada a tu ciudad.</span>
      </footer>
    </div>
  `,
})
export class PublicHomeComponent {}

import { Component, Input, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AiChatService } from '../../core/services/ai-chat.service';
import { AuthService } from '../../core/services/auth.service';

interface ChatMessage {
  sender: 'user' | 'assistant';
  text: string;
  sources?: string[];
}

@Component({
  selector: 'app-ai-chat',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div class="page-shell">
      <header class="page-header">
        <div>
          @if (!embedded) {
            <a routerLink="/home" class="back-link">← Volver al inicio</a>
          }
          <h2>Asistente IA · Green Move</h2>
        </div>
      </header>

      <section class="chat-box">
        <div class="messages">
          @if (messages().length === 0) {
            <p class="empty">
              Puedes preguntarme sobre cualquier tema. Para datos de Green Move, responderé
              con información real permitida para tu cuenta.
            </p>
          }

          @for (msg of messages(); track $index) {
            <div class="bubble" [class.user]="msg.sender === 'user'" [class.bot]="msg.sender === 'assistant'">
              <p>{{ msg.text }}</p>
              @if (msg.sources && msg.sources.length > 0) {
                <small class="sources">Fuentes: {{ msg.sources.join(', ') }}</small>
              }
            </div>
          }

          @if (sending()) {
            <p class="typing">Consultando al agente de movilidad...</p>
          }
        </div>

        <form class="chat-form" (ngSubmit)="send()">
          <input
            name="prompt"
            [(ngModel)]="prompt"
            placeholder="Escribe tu pregunta..."
            required
          />
          <button type="submit" [disabled]="sending()">Enviar</button>
        </form>
      </section>
    </div>
  `,
  styles: [`
    .page-shell { max-width: 820px; margin: 0 auto; padding: 1.5rem; }
    .page-header { margin-bottom: 1rem; }
    .back-link { color: #2e7d32; text-decoration: none; font-size: 0.9rem; font-weight: 600; }
    h2 { margin: 0.25rem 0 0; color: #1b5e20; }
    .chat-box { background: #fff; border-radius: 10px; border: 1px solid #e5ebe6; padding: 1rem; display: flex; flex-direction: column; gap: 1rem; }
    .messages { min-height: 280px; max-height: 420px; overflow-y: auto; display: flex; flex-direction: column; gap: 0.75rem; padding-right: 0.25rem; }
    .bubble { padding: 0.75rem 1rem; border-radius: 10px; max-width: 82%; }
    .bubble p { margin: 0; white-space: pre-line; }
    .bubble.user { align-self: flex-end; background: #2e7d32; color: #fff; }
    .bubble.bot { align-self: flex-start; background: #f0f4f1; color: #222; }
    .sources { display: block; margin-top: 0.35rem; opacity: 0.75; font-size: 0.78rem; }
    .chat-form { display: flex; gap: 0.5rem; }
    input { flex: 1; padding: 0.65rem 0.75rem; border: 1px solid #ccc; border-radius: 8px; }
    button { background: #2e7d32; color: #fff; border: none; padding: 0.65rem 1.1rem; border-radius: 8px; cursor: pointer; font-weight: 600; }
    .typing, .empty { color: #666; font-size: 0.92rem; }
  `],
})
export class AiChatComponent {
  @Input() embedded = false;

  private readonly chatService = inject(AiChatService);
  private readonly auth = inject(AuthService);

  prompt = '';
  sending = signal(false);
  messages = signal<ChatMessage[]>([]);

  send(): void {
    const text = this.prompt.trim();
    if (!text || this.sending()) return;

    const user = this.auth.currentUser();
    this.messages.update((curr) => [...curr, { sender: 'user', text }]);
    this.prompt = '';
    this.sending.set(true);

    this.chatService
      .sendMessage({
        message: text,
        user_id: user?.id,
        role: user?.rol,
      })
      .subscribe({
        next: (res) => {
          this.sending.set(false);
          this.messages.update((curr) => [
            ...curr,
            {
              sender: 'assistant',
              text: res.reply,
              sources: res.sources_used,
            },
          ]);
        },
        error: () => {
          this.sending.set(false);
          this.messages.update((curr) => [
            ...curr,
            {
              sender: 'assistant',
              text: 'No fue posible contactar al agente de IA. Verifica que el servicio esté activo.',
            },
          ]);
        },
      });
  }
}
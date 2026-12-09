import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import { ChatRequest, ChatResponse } from '../models/chat.model';

@Injectable({ providedIn: 'root' })
export class AiChatService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.aiAgentUrl;

  sendMessage(payload: ChatRequest) {
    return this.http.post<ChatResponse>(`${this.baseUrl}/chat`, payload);
  }
}
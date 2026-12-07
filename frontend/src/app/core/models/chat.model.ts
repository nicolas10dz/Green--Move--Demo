export interface ChatRequest {
  message: string;
  user_id?: number;
  role?: string;
}

export interface ChatResponse {
  reply: string;
  sources_used: string[];
}
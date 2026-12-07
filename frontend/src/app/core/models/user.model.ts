export type UserRole = 'PASAJERO' | 'CONDUCTOR' | 'ADMINISTRADOR';

export interface User {
  id: number;
  nombre: string;
  email: string;
  rol: UserRole;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  nombre: string;
  email: string;
  password: string;
  rol: UserRole;
}

export interface AuthResponse {
  token: string;
  id: number;
  nombre: string;
  rol: UserRole;
}
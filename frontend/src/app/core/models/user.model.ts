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
  telefono: string;
  password: string;
  rol: UserRole;
}

export interface RegisterResponse {
  message: string;
}

export interface LoginResponse {
  jwt: string;
  message: string;
}

export interface SessionUser {
  id: number;
  nombre: string;
  email: string;
  rol: UserRole;
}
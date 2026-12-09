import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  RegisterResponse,
  User,
  UserRole,
} from '../models/user.model';

const TOKEN_KEY = 'green_move_token';
const USER_KEY = 'green_move_user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly baseUrl = environment.apiUrl;

  currentUser = signal<User | null>(this.readStoredUser());

  register(payload: RegisterRequest) {
    return this.http.post<RegisterResponse>(`${this.baseUrl}/auth/register`, {
      nombre: payload.nombre,
      correo: payload.email,
      telefono: payload.telefono,
      contrasena: payload.password,
      rol: payload.rol.toLowerCase(),
    });
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  isAuthenticated(): boolean {
    return Boolean(this.getToken());
  }

  hasRole(roles: UserRole[]): boolean {
    const user = this.currentUser();
    return Boolean(user && roles.includes(user.rol));
  }

  login(payload: LoginRequest) {
    return this.http
      .post<LoginResponse>(`${this.baseUrl}/auth/login`, {
        correo: payload.email,
        contrasena: payload.password,
      })
      .pipe(tap((res) => this.saveSession(res.jwt, payload.email)));
  }

  private saveSession(token: string, email: string): void {
    const payload = this.decodeToken(token);
    const role = payload.rol.toUpperCase() as UserRole;
    const user: User = {
      id: payload.userId,
      nombre: payload.name ?? '',
      email,
      rol: role,
    };
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    this.currentUser.set(user);
  }

  private decodeToken(token: string): {
    userId: number;
    name: string;
    rol: UserRole;
  } {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const payload = JSON.parse(atob(base64)) as {
      userId: number;
      name: string;
      rol: UserRole;
    };
    return payload;
  }

  private readStoredUser(): User | null {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as User;
    } catch {
      return null;
    }
  }
}
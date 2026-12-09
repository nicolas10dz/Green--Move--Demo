import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () =>
      import('./features/public-home/public-home.component').then(
        (m) => m.PublicHomeComponent
      ),
  },
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./features/auth/register.component').then((m) => m.RegisterComponent),
  },
  {
    path: 'home',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/home/home.component').then((m) => m.HomeComponent),
  },
  {
    path: 'trips',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/trips/trips.component').then((m) => m.TripsComponent),
  },
  {
    path: 'vehicles',
    canActivate: [authGuard, roleGuard],
    data: { roles: ['CONDUCTOR', 'ADMINISTRADOR'] },
    loadComponent: () =>
      import('./features/vehicles/vehicles.component').then(
        (m) => m.VehiclesComponent
      ),
  },
  {
    path: 'tariffs',
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMINISTRADOR'] },
    loadComponent: () =>
      import('./features/tariffs/tariffs.component').then(
        (m) => m.TariffsComponent
      ),
  },
  {
    path: 'payments',
    canActivate: [authGuard, roleGuard],
    data: { roles: ['PASAJERO', 'ADMINISTRADOR'] },
    loadComponent: () =>
      import('./features/payments/payments.component').then(
        (m) => m.PaymentsComponent
      ),
  },
  {
    path: 'metrics',
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMINISTRADOR'] },
    loadComponent: () =>
      import('./features/metrics/metrics.component').then(
        (m) => m.MetricsComponent
      ),
  },
  {
    path: 'notifications',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/notifications/notifications.component').then(
        (m) => m.NotificationsComponent
      ),
  },
  {
    path: 'ai-chat',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/ai-chat/ai-chat.component').then(
        (m) => m.AiChatComponent
      ),
  },
  {
    path: '**',
    redirectTo: 'login',
  },
];
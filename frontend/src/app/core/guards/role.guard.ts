import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateFn, Router } from '@angular/router';
import { User, UserRole } from '../models/user.model';

const USER_KEY = 'green_move_user';

export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const router = inject(Router);
  const allowedRoles = (route.data['roles'] as UserRole[] | undefined) ?? [];

  const rawUser = localStorage.getItem(USER_KEY);
  if (!rawUser) {
    return router.createUrlTree(['/login']);
  }

  try {
    const user = JSON.parse(rawUser) as User;
    if (allowedRoles.length === 0 || allowedRoles.includes(user.rol)) {
      return true;
    }
  } catch {
    return router.createUrlTree(['/login']);
  }

  return router.createUrlTree(['/home']);
};
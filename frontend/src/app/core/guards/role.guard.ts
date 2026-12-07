import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { UserRole } from '../models/auth';

export const roleGuard: CanActivateFn = (route) => {

  const authService = inject(AuthService);
  const router = inject(Router);

  const allowedRoles = route.data['roles'] as UserRole[];
  const currentRole = authService.getRole();

  if (
    currentRole &&
    allowedRoles?.includes(currentRole)
  ) {
    return true;
  }

  return router.createUrlTree(['/']);
};
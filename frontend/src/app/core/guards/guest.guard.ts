import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { inject } from '@angular/core';
import { catchError, map, of } from 'rxjs';

export const guestGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isLoggedIn()) {
    return router.createUrlTree(['/']);
  }

  if (authService.getRefreshToken()) {

    return authService.refreshSession().pipe(
      map(() => router.createUrlTree(['/'])),
      catchError(() => of(true))
    );
  }

  return true;
};

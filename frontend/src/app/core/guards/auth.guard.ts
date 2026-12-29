import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { catchError, map, of } from 'rxjs';
import { AuthModalService } from '../services/auth-modal.service';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const authModalService = inject(AuthModalService);
  const router = inject(Router);

  const openLoginPopup = () => {
    authModalService.openLogin(state.url);
    return router.navigated ? false : router.createUrlTree(['/']);
  };

  if (authService.isLoggedIn()) {
    return true;
  }

  if (authService.getRefreshToken()) {
    return authService.refreshSession().pipe(
      map(() => true),
      catchError(() => of(openLoginPopup()))
    );
  }

  return openLoginPopup();
};

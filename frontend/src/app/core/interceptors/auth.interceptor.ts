
import { inject } from '@angular/core';
import {
  HttpInterceptorFn,
  HttpErrorResponse
} from '@angular/common/http';

import { Router } from '@angular/router';

import {
  catchError,
  switchMap,
  throwError
} from 'rxjs';

import { AuthModalService } from '../services/auth-modal.service';
import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);
  const authModalService = inject(AuthModalService);
  const router = inject(Router);

  const isAuthEndpoint =
    req.url.includes('/auth/login') ||
    req.url.includes('/auth/register') ||
    req.url.includes('/auth/refresh') ||
    req.url.includes('/auth/logout') ||
    req.url.includes('/users/register');

  if (isAuthEndpoint) {
    return next(req);
  }

  const token = authService.getAccessToken();

  const authRequest = token
    ? req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    })
    : req;

  return next(authRequest).pipe(

    catchError((error: HttpErrorResponse) => {

      if (error.status !== 401 || !token) {
        return throwError(() => error);
      }

      return authService.refreshSession().pipe(

        switchMap(response => {

          const newToken = response.data.token;

          const retryRequest = req.clone({
            setHeaders: {
              Authorization: `Bearer ${newToken}`
            }
          });

          return next(retryRequest);
        }),

        catchError(refreshError => {

          authService.clearSession();

          authModalService.openLogin(router.url);

          return throwError(() => refreshError);
        })
      );
    })
  );
};

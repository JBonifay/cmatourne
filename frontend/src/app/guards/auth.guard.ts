import { HttpClient } from '@angular/common/http';
import { inject } from '@angular/core';
import { CanActivateFn, Router, UrlTree } from '@angular/router';
import { Observable, catchError, map, of } from 'rxjs';

import { CurrentUser } from '../models/types';

/**
 * Garde la route /app : un visiteur non connecté est renvoyé vers la landing.
 * En mode démo (login Google non configuré), l'app reste accessible.
 */
export const authGuard: CanActivateFn = (): Observable<boolean | UrlTree> => {
  const http = inject(HttpClient);
  const router = inject(Router);
  return http.get<CurrentUser>('/api/me').pipe(
    map((user) => (user.authenticated || !user.loginAvailable ? true : router.createUrlTree(['/']))),
    catchError(() => of(router.createUrlTree(['/']))),
  );
};

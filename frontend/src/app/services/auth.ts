import { HttpClient } from '@angular/common/http';
import { Injectable, Signal, inject, signal } from '@angular/core';

import { CurrentUser } from '../models/types';

const GOOGLE_LOGIN_URL = '/oauth2/authorization/google';

/**
 * Session utilisateur : charge /api/me au démarrage et expose l'état en signaux.
 * La connexion Google est une navigation pleine page (pas un XHR).
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly loadingState = signal(true);
  private readonly authenticatedState = signal(false);
  private readonly emailState = signal<string | null>(null);
  private readonly nameState = signal<string | null>(null);

  readonly loading: Signal<boolean> = this.loadingState.asReadonly();
  readonly authenticated: Signal<boolean> = this.authenticatedState.asReadonly();
  readonly email: Signal<string | null> = this.emailState.asReadonly();
  readonly name: Signal<string | null> = this.nameState.asReadonly();

  constructor() {
    this.http.get<CurrentUser>('/api/me').subscribe({
      next: (user) => {
        this.authenticatedState.set(user.authenticated);
        this.emailState.set(user.email ?? null);
        this.nameState.set(user.name ?? null);
        this.loadingState.set(false);
      },
      error: () => {
        this.authenticatedState.set(false);
        this.loadingState.set(false);
      },
    });
  }

  login(): void {
    window.location.href = GOOGLE_LOGIN_URL;
  }

  logout(): void {
    this.http.post('/api/logout', {}).subscribe({
      next: () => {
        window.location.href = '/';
      },
      error: () => {
        window.location.href = '/';
      },
    });
  }
}

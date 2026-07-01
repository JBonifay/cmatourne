import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, Signal, inject, signal } from '@angular/core';

import { BillingStatus, CheckoutSession } from '../models/types';

/**
 * Abonnement : expose l'état de facturation en signaux.
 * `enabled` à false signifie que la facturation est désactivée → accès complet.
 */
@Injectable({ providedIn: 'root' })
export class BillingService {
  private readonly http = inject(HttpClient);

  private readonly enabledState = signal(false);
  private readonly activeState = signal(false);
  private readonly loadingState = signal(false);

  readonly enabled: Signal<boolean> = this.enabledState.asReadonly();
  readonly active: Signal<boolean> = this.activeState.asReadonly();
  readonly loading: Signal<boolean> = this.loadingState.asReadonly();

  load(): void {
    this.loadingState.set(true);
    this.http.get<BillingStatus>('/api/billing/status').subscribe({
      next: (status) => {
        this.enabledState.set(status.enabled);
        this.activeState.set(status.active);
        this.loadingState.set(false);
      },
      error: () => {
        // statut indisponible : on n'affiche pas de paywall à tort
        this.enabledState.set(false);
        this.loadingState.set(false);
      },
    });
  }

  startCheckout(): void {
    this.http.post<CheckoutSession>('/api/billing/checkout-session', {}).subscribe({
      next: (session) => {
        window.location.href = session.url;
      },
      error: (checkoutError: unknown) => {
        if (checkoutError instanceof HttpErrorResponse && checkoutError.status === 401) {
          window.location.href = '/oauth2/authorization/google';
        }
      },
    });
  }
}

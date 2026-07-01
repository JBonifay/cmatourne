import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';

import { Appointment, ChatMessage, ConversationResponse } from '../models/types';

/** Le backend a répondu 402 : l'essai est terminé et aucun abonnement n'est actif. */
export class SubscriptionRequiredError extends Error {
  constructor() {
    super('Abonnement requis pour continuer.');
    this.name = 'SubscriptionRequiredError';
  }
}

@Injectable({ providedIn: 'root' })
export class ConversationApi {
  private readonly http = inject(HttpClient);

  sendMessage(message: string, history: readonly ChatMessage[]): Observable<ConversationResponse> {
    return this.http
      .post<ConversationResponse>('/api/conversation', {
        message,
        history: history.map((turn) => ({ speaker: turn.speaker, text: turn.text })),
      })
      .pipe(
        catchError((error: unknown) =>
          throwError(() =>
            httpStatus(error) === 402
              ? new SubscriptionRequiredError()
              : new Error(`L'assistant n'a pas pu répondre (HTTP ${httpStatus(error)})`),
          ),
        ),
      );
  }

  fetchAppointments(): Observable<Appointment[]> {
    return this.http
      .get<Appointment[]>('/api/appointments')
      .pipe(
        catchError((error: unknown) =>
          throwError(() => new Error(`Impossible de charger l'agenda (HTTP ${httpStatus(error)})`)),
        ),
      );
  }
}

function httpStatus(error: unknown): number {
  return error instanceof HttpErrorResponse ? error.status : 0;
}

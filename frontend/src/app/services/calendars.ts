import { HttpClient } from '@angular/common/http';
import { Injectable, Signal, inject, signal } from '@angular/core';

import { CalendarInfo } from '../models/types';

const STORAGE_KEY = 'calendarvoice.selectedCalendarId';

/**
 * Agendas Google de l'utilisateur : liste et sélection courante en signaux.
 * La sélection vit dans la session HTTP côté serveur ; l'id choisi est aussi
 * conservé en localStorage pour restaurer le choix après un redémarrage du backend.
 */
@Injectable({ providedIn: 'root' })
export class CalendarService {
  private readonly http = inject(HttpClient);

  private readonly calendarsState = signal<CalendarInfo[]>([]);
  private readonly selectedIdState = signal<string | null>(null);

  readonly calendars: Signal<CalendarInfo[]> = this.calendarsState.asReadonly();
  readonly selectedId: Signal<string | null> = this.selectedIdState.asReadonly();

  /**
   * Charge la liste des agendas. En cas d'erreur (401 inclus), la liste reste vide.
   * `onSelectionRestored` est appelé si le choix mémorisé a dû être ré-appliqué
   * côté serveur (session réinitialisée), afin que l'appelant recharge l'agenda.
   */
  load(onSelectionRestored?: () => void): void {
    this.http.get<CalendarInfo[]>('/api/calendars').subscribe({
      next: (calendars) => {
        this.calendarsState.set(calendars);
        const backendSelected = calendars.find((calendar) => calendar.selected);
        this.selectedIdState.set(backendSelected?.id ?? null);
        this.restoreStoredSelection(calendars, backendSelected?.id ?? null, onSelectionRestored);
      },
      error: () => {
        // non connecté ou backend indisponible : pas de sélecteur, pas de crash
        this.calendarsState.set([]);
        this.selectedIdState.set(null);
      },
    });
  }

  /** Sélectionne un agenda côté serveur, puis reflète le choix dans les signaux. */
  select(id: string, onSelected?: () => void): void {
    this.http.put<void>('/api/calendars/selected', { id }).subscribe({
      next: () => {
        this.applySelection(id);
        onSelected?.();
      },
      error: () => {
        // la sélection précédente reste affichée
      },
    });
  }

  private restoreStoredSelection(
    calendars: readonly CalendarInfo[],
    backendSelectedId: string | null,
    onSelectionRestored?: () => void,
  ): void {
    const storedId = readStoredId();
    if (storedId === null || storedId === backendSelectedId) {
      return;
    }
    if (!calendars.some((calendar) => calendar.id === storedId)) {
      return;
    }
    // Le backend a perdu la session : on ré-applique le choix de l'utilisateur.
    this.select(storedId, onSelectionRestored);
  }

  private applySelection(id: string): void {
    this.selectedIdState.set(id);
    this.calendarsState.update((calendars) =>
      calendars.map((calendar) => ({ ...calendar, selected: calendar.id === id })),
    );
    try {
      localStorage.setItem(STORAGE_KEY, id);
    } catch {
      // stockage indisponible (mode privé) : la sélection serveur suffit
    }
  }
}

function readStoredId(): string | null {
  try {
    return localStorage.getItem(STORAGE_KEY);
  } catch {
    return null;
  }
}

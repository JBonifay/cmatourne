import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, throwError } from 'rxjs';

import { SubscriptionRequiredError } from './conversation-api';

interface TranscriptionResponse {
  text: string;
}

/** Extension de fichier déduite du type MIME produit par le navigateur. */
const EXTENSIONS: Record<string, string> = {
  'audio/webm': 'webm',
  'audio/ogg': 'ogg',
  'audio/mp4': 'mp4',
  'audio/mpeg': 'mp3',
  'audio/wav': 'wav',
};

function fileName(mimeType: string): string {
  const baseType = mimeType.split(';', 1)[0];
  return `clip.${EXTENSIONS[baseType] ?? 'webm'}`;
}

@Injectable({ providedIn: 'root' })
export class TranscriptionApi {
  private readonly http = inject(HttpClient);

  /** Envoie l'extrait audio au backend et renvoie sa transcription. */
  transcribe(clip: Blob): Observable<string> {
    const form = new FormData();
    form.append('audio', clip, fileName(clip.type));
    return this.http.post<TranscriptionResponse>('/api/transcription', form).pipe(
      map((response) => response.text),
      catchError((error: unknown) =>
        throwError(() =>
          httpStatus(error) === 402
            ? new SubscriptionRequiredError()
            : new Error(`La transcription a échoué (HTTP ${httpStatus(error)})`),
        ),
      ),
    );
  }
}

function httpStatus(error: unknown): number {
  return error instanceof HttpErrorResponse ? error.status : 0;
}

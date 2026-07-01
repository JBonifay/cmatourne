import { HttpClient } from '@angular/common/http';
import { Injectable, Signal, inject, signal } from '@angular/core';

/** Le LLM glisse parfois du Markdown : on ne le lit jamais à voix haute. */
export function stripMarkdown(text: string): string {
  return text
    .replace(/[*_`#]+/g, '')
    .replace(/^\s*-\s+/gm, '')
    .replace(/\s{2,}/g, ' ')
    .trim();
}

/**
 * Lecture à voix haute via le TTS serveur : POST /api/speech renvoie un MP3 joué
 * par un élément Audio. Même voix française sur tous les navigateurs, là où la
 * Web Speech API donnait des voix robotiques (espeak) selon l'OS.
 */
@Injectable({ providedIn: 'root' })
export class SpeechPlaybackService {
  private readonly http = inject(HttpClient);

  private readonly speakingState = signal(false);
  readonly speaking: Signal<boolean> = this.speakingState.asReadonly();

  private current: HTMLAudioElement | null = null;
  private currentUrl: string | null = null;

  speak(text: string): void {
    const clean = stripMarkdown(text);
    if (clean.length === 0) {
      return;
    }
    this.stop();
    this.http.post('/api/speech', { text: clean }, { responseType: 'blob' }).subscribe({
      next: (blob) => this.play(blob),
      error: () => {
        // lecture best-effort : un échec TTS ne doit pas interrompre la conversation
      },
    });
  }

  stop(): void {
    if (this.current) {
      this.current.pause();
      this.current = null;
    }
    if (this.currentUrl) {
      URL.revokeObjectURL(this.currentUrl);
      this.currentUrl = null;
    }
    this.speakingState.set(false);
  }

  private play(blob: Blob): void {
    const url = URL.createObjectURL(blob);
    const audio = new Audio(url);
    this.current = audio;
    this.currentUrl = url;
    this.speakingState.set(true);
    audio.onended = () => this.stop();
    audio.onerror = () => this.stop();
    void audio.play().catch(() => this.stop());
  }
}

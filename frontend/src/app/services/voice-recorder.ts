import { Injectable, Signal, signal } from '@angular/core';

export type AudioClipHandler = (clip: Blob) => void;

/** DOMException.name → message utilisateur. */
const ERROR_MESSAGES: Record<string, string> = {
  NotAllowedError: "L'accès au micro a été refusé — autorisez-le dans votre navigateur.",
  NotFoundError: 'Aucun micro détecté.',
  NotReadableError: 'Le micro est déjà utilisé par une autre application.',
};

function recorderSupported(): boolean {
  return (
    typeof navigator !== 'undefined' &&
    navigator.mediaDevices?.getUserMedia !== undefined &&
    typeof MediaRecorder !== 'undefined'
  );
}

/**
 * Enregistre l'audio du micro en push-to-talk via MediaRecorder + getUserMedia
 * (supportés par Chrome, Firefox, Safari 14.1+, Edge et mobile, contrairement à
 * la Web Speech API). start() ouvre le micro, stop() le ferme et remet l'extrait
 * audio complet à onClip, qui le fait transcrire côté serveur.
 */
@Injectable({ providedIn: 'root' })
export class VoiceRecorderService {
  readonly supported: boolean = recorderSupported();

  private readonly listeningState = signal(false);
  private readonly recordingErrorState = signal<string | null>(null);

  readonly listening: Signal<boolean> = this.listeningState.asReadonly();
  readonly recordingError: Signal<string | null> = this.recordingErrorState.asReadonly();

  private recorder: MediaRecorder | null = null;
  private stream: MediaStream | null = null;
  private chunks: Blob[] = [];
  private canceled = false;

  async start(onClip: AudioClipHandler): Promise<void> {
    if (!this.supported || this.recorder) {
      return;
    }
    this.recordingErrorState.set(null);
    this.canceled = false;
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      this.stream = stream;
      const recorder = new MediaRecorder(stream);
      this.chunks = [];

      recorder.ondataavailable = (event: BlobEvent) => {
        if (event.data.size > 0) {
          this.chunks.push(event.data);
        }
      };

      recorder.onstop = () => {
        this.releaseStream();
        this.recorder = null;
        this.listeningState.set(false);
        if (this.canceled) {
          this.chunks = [];
          return;
        }
        const clip = new Blob(this.chunks, { type: recorder.mimeType || 'audio/webm' });
        if (clip.size > 0) {
          onClip(clip);
        }
      };

      this.recorder = recorder;
      this.listeningState.set(true);
      recorder.start();
    } catch (error: unknown) {
      this.releaseStream();
      this.listeningState.set(false);
      const name = error instanceof DOMException ? error.name : '';
      this.recordingErrorState.set(ERROR_MESSAGES[name] ?? "Impossible d'accéder au micro.");
    }
  }

  stop(): void {
    this.recorder?.stop();
  }

  /** Arrête l'enregistrement et jette l'extrait : rien n'est transcrit ni envoyé. */
  cancel(): void {
    if (!this.recorder) {
      return;
    }
    this.canceled = true;
    this.recorder.stop();
  }

  private releaseStream(): void {
    this.stream?.getTracks().forEach((track) => track.stop());
    this.stream = null;
  }
}

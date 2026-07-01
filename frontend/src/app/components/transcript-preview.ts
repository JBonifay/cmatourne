import { Component, input } from '@angular/core';

@Component({
  selector: 'app-transcript-preview',
  template: `
    @if (listening()) {
      <p class="transcript-preview">Je vous écoute…</p>
    } @else if (transcribing()) {
      <p class="transcript-preview">Transcription en cours…</p>
    }
  `,
  styles: `
    :host {
      display: contents;
    }

    .transcript-preview {
      align-self: center;
      max-width: 80%;
      margin: 0.5rem 0 0;
      padding: 0.5rem 0.95rem;
      border-radius: 14px;
      background: var(--bubble);
      color: var(--muted);
      font-style: italic;
      text-align: center;
    }
  `,
})
export class TranscriptPreview {
  readonly listening = input.required<boolean>();
  readonly transcribing = input.required<boolean>();
}

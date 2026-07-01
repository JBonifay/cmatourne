import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-mic-button',
  template: `
    @if (supported()) {
      <div class="mic-actions">
        <button
          type="button"
          [class]="listening() ? 'mic-button listening' : 'mic-button'"
          [disabled]="disabled()"
          (click)="toggle()"
        >
          {{ listening() ? '◼ Terminer et envoyer' : '🎙 Parler' }}
        </button>
        @if (listening()) {
          <button type="button" class="cancel-button" (click)="cancel.emit()">Annuler</button>
        }
      </div>
    } @else {
      <p class="mic-unsupported">
        Le micro n'est pas accessible dans ce navigateur. Vérifiez que vous êtes en HTTPS et
        que l'enregistrement audio est autorisé.
      </p>
    }
  `,
  styles: `
    :host {
      display: contents;
    }

    .mic-actions {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 0.55rem;
    }

    .mic-button {
      margin-top: 1.1rem;
      padding: 0.9rem 1.7rem;
      font: inherit;
      font-size: 1.04rem;
      font-weight: 600;
      letter-spacing: -0.012em;
      border: none;
      border-radius: 980px;
      background: var(--accent);
      color: #fff;
      cursor: pointer;
      align-self: center;
      box-shadow: 0 1px 2px rgba(10, 90, 77, 0.35);
      transition:
        transform 0.15s ease,
        box-shadow 0.15s ease,
        background 0.15s ease;
    }

    .mic-button:hover:not(:disabled) {
      background: var(--accent-ink, #0a5a4d);
      transform: translateY(-2px);
      box-shadow: 0 12px 26px -10px rgba(10, 90, 77, 0.5);
    }

    .mic-button:disabled {
      opacity: 0.5;
      cursor: wait;
    }

    .mic-button.listening {
      background: #e0483d;
      box-shadow: 0 1px 2px rgba(176, 57, 47, 0.4);
      animation: pulse 1.4s ease-in-out infinite;
    }

    .mic-button.listening:hover {
      background: #cf3c32;
    }

    @keyframes pulse {
      0%,
      100% {
        box-shadow: 0 0 0 0 rgba(224, 72, 61, 0.45);
      }
      50% {
        box-shadow: 0 0 0 12px rgba(224, 72, 61, 0);
      }
    }

    @media (prefers-reduced-motion: reduce) {
      .mic-button.listening {
        animation: none;
      }
    }

    .cancel-button {
      padding: 0.5rem 1.25rem;
      font: inherit;
      font-size: 0.92rem;
      font-weight: 600;
      color: var(--accent-ink, #0a5a4d);
      background: transparent;
      border: 1px solid rgba(10, 90, 77, 0.3);
      border-radius: 980px;
      cursor: pointer;
      transition:
        background 0.15s ease,
        border-color 0.15s ease;
    }

    .cancel-button:hover {
      background: rgba(10, 90, 77, 0.07);
      border-color: rgba(10, 90, 77, 0.5);
    }

    .mic-unsupported {
      color: #b5392f;
      text-align: center;
      font-size: 0.92rem;
    }
  `,
})
export class MicButton {
  readonly supported = input.required<boolean>();
  readonly listening = input.required<boolean>();
  readonly disabled = input.required<boolean>();

  readonly start = output<void>();
  readonly stop = output<void>();
  readonly cancel = output<void>();

  protected toggle(): void {
    if (this.listening()) {
      this.stop.emit();
    } else {
      this.start.emit();
    }
  }
}

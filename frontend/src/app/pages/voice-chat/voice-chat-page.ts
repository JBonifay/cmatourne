import { Component, computed, effect, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { AppointmentList } from '../../components/appointment-list';
import { MessageList } from '../../components/message-list';
import { MicButton } from '../../components/mic-button';
import { TranscriptPreview } from '../../components/transcript-preview';
import { Appointment, ChatMessage } from '../../models/types';
import { AuthService } from '../../services/auth';
import { BillingService } from '../../services/billing';
import { CalendarService } from '../../services/calendars';
import { ConversationApi, SubscriptionRequiredError } from '../../services/conversation-api';
import { SpeechPlaybackService, stripMarkdown } from '../../services/speech-playback';
import { TranscriptionApi } from '../../services/transcription-api';
import { VoiceRecorderService } from '../../services/voice-recorder';
import { APP_VERSION } from '../../../version';

@Component({
  selector: 'app-voice-chat-page',
  imports: [AppointmentList, MessageList, MicButton, TranscriptPreview, RouterLink],
  templateUrl: './voice-chat-page.html',
  styleUrl: './voice-chat-page.css',
})
export class VoiceChatPage {
  private readonly conversationApi = inject(ConversationApi);
  private readonly transcriptionApi = inject(TranscriptionApi);
  protected readonly speechPlayback = inject(SpeechPlaybackService);
  protected readonly voiceRecorder = inject(VoiceRecorderService);
  protected readonly auth = inject(AuthService);
  protected readonly billing = inject(BillingService);
  protected readonly calendarService = inject(CalendarService);

  protected readonly version = APP_VERSION;

  protected readonly messages = signal<ChatMessage[]>([]);
  protected readonly appointments = signal<Appointment[]>([]);
  protected readonly sending = signal(false);
  protected readonly transcribing = signal(false);
  protected readonly error = signal<string | null>(null);
  private readonly subscriptionRequired = signal(false);

  protected readonly displayedError = computed(
    () => this.error() ?? this.voiceRecorder.recordingError(),
  );

  protected readonly paywalled = computed(
    () => this.subscriptionRequired() || (this.billing.enabled() && !this.billing.active()),
  );

  private calendarsRequested = false;

  constructor() {
    this.billing.load();
    this.refreshAppointments();
    effect(() => {
      if (this.calendarsRequested || this.auth.loading() || this.billing.loading()) {
        return;
      }
      if (this.auth.authenticated() && !this.paywalled()) {
        this.calendarsRequested = true;
        this.calendarService.load(() => this.refreshAppointments());
      }
    });
  }

  protected changeCalendar(event: Event): void {
    const target = event.target;
    if (target instanceof HTMLSelectElement) {
      this.calendarService.select(target.value, () => this.refreshAppointments());
    }
  }

  protected startListening(): void {
    void this.voiceRecorder.start((clip) => this.transcribeAndSend(clip));
  }

  protected stopListening(): void {
    this.voiceRecorder.stop();
  }

  protected cancelListening(): void {
    this.voiceRecorder.cancel();
  }

  protected subscribe(): void {
    this.billing.startCheckout();
  }

  protected logout(): void {
    this.auth.logout();
  }

  private transcribeAndSend(clip: Blob): void {
    this.error.set(null);
    this.transcribing.set(true);
    this.transcriptionApi.transcribe(clip).subscribe({
      next: (text) => {
        this.transcribing.set(false);
        if (text.trim().length === 0) {
          this.error.set("Je n'ai rien entendu, réessayez.");
          return;
        }
        this.sendUtterance(text);
      },
      error: (transcribeError: unknown) => {
        this.transcribing.set(false);
        if (transcribeError instanceof SubscriptionRequiredError) {
          this.subscriptionRequired.set(true);
        } else {
          this.error.set(
            transcribeError instanceof Error ? transcribeError.message : 'Erreur inattendue',
          );
        }
      },
    });
  }

  private sendUtterance(text: string): void {
    this.error.set(null);
    this.sending.set(true);
    const history = this.messages();
    this.messages.update((previous) => [...previous, { speaker: 'USER', text }]);
    this.conversationApi.sendMessage(text, history).subscribe({
      next: (response) => {
        this.messages.update((previous) => [
          ...previous,
          { speaker: 'ASSISTANT', text: stripMarkdown(response.reply) },
        ]);
        this.speechPlayback.speak(response.reply);
        if (response.actions.length > 0) {
          this.refreshAppointments();
        }
        this.sending.set(false);
      },
      error: (sendError: unknown) => {
        if (sendError instanceof SubscriptionRequiredError) {
          this.subscriptionRequired.set(true);
        } else {
          this.error.set(sendError instanceof Error ? sendError.message : 'Erreur inattendue');
        }
        this.sending.set(false);
      },
    });
  }

  private refreshAppointments(): void {
    this.conversationApi.fetchAppointments().subscribe({
      next: (appointments) => this.appointments.set(appointments),
      error: () => {
        // le panneau agenda reste sur son dernier état connu
      },
    });
  }
}

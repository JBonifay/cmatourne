package com.calendarvoice.application;

import com.calendarvoice.domain.conversation.AudioClip;
import com.calendarvoice.domain.conversation.SpeechTranscriber;
import com.calendarvoice.domain.conversation.Transcript;

public class TranscribeSpeech {

    private final SpeechTranscriber transcriber;

    public TranscribeSpeech(SpeechTranscriber transcriber) {
        this.transcriber = transcriber;
    }

    public Transcript execute(AudioClip clip) {
        return transcriber.transcribe(clip);
    }
}

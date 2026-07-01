package com.calendarvoice.application;

import com.calendarvoice.domain.conversation.SpeechAudio;
import com.calendarvoice.domain.conversation.SpeechSynthesizer;

public class SynthesizeSpeech {

    private final SpeechSynthesizer synthesizer;

    public SynthesizeSpeech(SpeechSynthesizer synthesizer) {
        this.synthesizer = synthesizer;
    }

    public SpeechAudio execute(String text) {
        return synthesizer.synthesize(text);
    }
}

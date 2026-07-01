package com.calendarvoice.application;

import com.calendarvoice.AbstractUnitTest;
import com.calendarvoice.domain.conversation.AudioClip;
import com.calendarvoice.domain.conversation.Transcript;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class TranscribeSpeechTest extends AbstractUnitTest {

    TranscribeSpeech transcribeSpeech = new TranscribeSpeech(
            clip -> new Transcript("Planifie une prise de sang mardi à 15h"));

    @Test
    void should_returnTranscript_forAudioClip() {
        Transcript transcript = transcribeSpeech.execute(
                new AudioClip("audio".getBytes(StandardCharsets.UTF_8), "audio/webm"));

        assertThat(transcript.text()).isEqualTo("Planifie une prise de sang mardi à 15h");
    }
}

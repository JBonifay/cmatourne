package com.calendarvoice.application;

import com.calendarvoice.AbstractUnitTest;
import com.calendarvoice.domain.conversation.SpeechAudio;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class SynthesizeSpeechTest extends AbstractUnitTest {

    SynthesizeSpeech synthesizeSpeech = new SynthesizeSpeech(
            text -> new SpeechAudio(text.getBytes(StandardCharsets.UTF_8), "audio/mpeg"));

    @Test
    void should_returnSpeechAudio_forText() {
        SpeechAudio audio = synthesizeSpeech.execute("Bonjour");

        assertThat(audio.data()).isEqualTo("Bonjour".getBytes(StandardCharsets.UTF_8));
        assertThat(audio.mediaType()).isEqualTo("audio/mpeg");
    }
}

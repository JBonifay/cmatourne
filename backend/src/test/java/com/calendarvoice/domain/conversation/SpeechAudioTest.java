package com.calendarvoice.domain.conversation;

import com.calendarvoice.AbstractUnitTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SpeechAudioTest extends AbstractUnitTest {

    byte[] data = {1, 2, 3};

    @Test
    void should_trimMediaType_whenCreated() {
        SpeechAudio audio = new SpeechAudio(data, "  audio/mpeg  ");

        assertThat(audio.mediaType()).isEqualTo("audio/mpeg");
    }

    @Test
    void should_reject_whenDataIsEmpty() {
        assertThatThrownBy(() -> new SpeechAudio(new byte[0], "audio/mpeg"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void should_reject_whenMediaTypeIsBlank() {
        assertThatThrownBy(() -> new SpeechAudio(data, "  "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

package com.calendarvoice.domain.conversation;

import com.calendarvoice.AbstractUnitTest;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AudioClipTest extends AbstractUnitTest {

    byte[] data = "audio".getBytes(StandardCharsets.UTF_8);

    @Test
    void should_trimMediaType_whenCreated() {
        AudioClip clip = new AudioClip(data, "  audio/webm  ");

        assertThat(clip.mediaType()).isEqualTo("audio/webm");
    }

    @Test
    void should_reject_whenDataIsEmpty() {
        assertThatThrownBy(() -> new AudioClip(new byte[0], "audio/webm"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void should_reject_whenMediaTypeIsBlank() {
        assertThatThrownBy(() -> new AudioClip(data, "  "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

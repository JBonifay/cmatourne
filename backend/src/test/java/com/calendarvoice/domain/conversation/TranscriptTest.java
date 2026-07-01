package com.calendarvoice.domain.conversation;

import com.calendarvoice.AbstractUnitTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TranscriptTest extends AbstractUnitTest {

    @Test
    void should_trimText() {
        assertThat(new Transcript("  bonjour  ").text()).isEqualTo("bonjour");
    }

    @Test
    void should_beEmpty_whenTextIsNull() {
        Transcript transcript = new Transcript(null);

        assertThat(transcript.isEmpty()).isTrue();
        assertThat(transcript.text()).isEmpty();
    }

    @Test
    void should_beEmpty_whenTextIsBlank() {
        assertThat(new Transcript("   ").isEmpty()).isTrue();
    }
}

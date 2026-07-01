package com.calendarvoice.domain.conversation;

import com.calendarvoice.AbstractUnitTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class ConversationHistoryTest extends AbstractUnitTest {

    @Test
    void should_keepOnlyMostRecentTurns_whenHistoryExceedsLimit() {
        List<ConversationTurn> turns = IntStream.rangeClosed(1, 15)
                .mapToObj(i -> new ConversationTurn(Speaker.USER, "message " + i))
                .toList();

        ConversationHistory history = new ConversationHistory(turns);

        assertThat(history.turns()).hasSize(10);
        assertThat(history.turns().getFirst().text()).isEqualTo("message 6");
        assertThat(history.turns().getLast().text()).isEqualTo("message 15");
    }

    @Test
    void should_beEmpty_whenConversationStarts() {
        assertThat(ConversationHistory.empty().turns()).isEmpty();
    }
}

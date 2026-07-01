package com.calendarvoice.application;

import com.calendarvoice.AbstractUnitTest;
import com.calendarvoice.domain.conversation.AssistantReply;
import com.calendarvoice.domain.conversation.ConversationHistory;
import com.calendarvoice.domain.conversation.Utterance;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HandleUserUtteranceTest extends AbstractUnitTest {

    HandleUserUtterance handleUserUtterance = new HandleUserUtterance(
            (utterance, history) -> new AssistantReply(utterance.text(), List.of()));

    @Test
    void should_returnAssistantReply_forUserUtterance() {
        AssistantReply reply = handleUserUtterance.execute(
                new Utterance("Planifie une prise de sang mardi à 15h"),
                ConversationHistory.empty());

        assertThat(reply.message()).contains("Planifie une prise de sang mardi à 15h");
        assertThat(reply.actions()).isEmpty();
    }
}

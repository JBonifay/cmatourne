package com.calendarvoice.application;

import com.calendarvoice.domain.conversation.AssistantReply;
import com.calendarvoice.domain.conversation.ConversationHistory;
import com.calendarvoice.domain.conversation.SchedulingAssistant;
import com.calendarvoice.domain.conversation.Utterance;

public class HandleUserUtterance {

    private final SchedulingAssistant assistant;

    public HandleUserUtterance(SchedulingAssistant assistant) {
        this.assistant = assistant;
    }

    public AssistantReply execute(Utterance utterance, ConversationHistory history) {
        return assistant.converse(utterance, history);
    }
}

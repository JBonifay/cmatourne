package com.calendarvoice.domain.conversation;

import java.util.List;

public record AssistantReply(String message, List<PerformedAction> actions) {

    public AssistantReply {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("L'assistant doit toujours répondre quelque chose");
        }
        actions = actions == null ? List.of() : List.copyOf(actions);
    }
}

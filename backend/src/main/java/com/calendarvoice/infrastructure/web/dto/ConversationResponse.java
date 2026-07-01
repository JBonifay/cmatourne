package com.calendarvoice.infrastructure.web.dto;

import com.calendarvoice.domain.conversation.AssistantReply;

import java.util.List;

public record ConversationResponse(String reply, List<ActionDto> actions) {

    public record ActionDto(String kind, String summary) {
    }

    public static ConversationResponse from(AssistantReply assistantReply) {
        List<ActionDto> actions = assistantReply.actions().stream()
                .map(action -> new ActionDto(action.kind().name(), action.summary()))
                .toList();
        return new ConversationResponse(assistantReply.message(), actions);
    }
}

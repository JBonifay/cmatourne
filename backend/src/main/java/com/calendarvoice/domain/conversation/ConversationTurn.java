package com.calendarvoice.domain.conversation;

public record ConversationTurn(Speaker speaker, String text) {

    public ConversationTurn {
        if (speaker == null) {
            throw new IllegalArgumentException("Un tour de conversation doit avoir un locuteur");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Un tour de conversation ne peut pas être vide");
        }
    }
}

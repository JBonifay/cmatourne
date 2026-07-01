package com.calendarvoice.domain.conversation;

import java.util.List;

/**
 * Les derniers tours de la conversation, bornés pour rester transportables à chaque requête.
 */
public record ConversationHistory(List<ConversationTurn> turns) {

    static final int MAX_TURNS = 10;

    public ConversationHistory {
        if (turns == null) {
            throw new IllegalArgumentException("L'historique de conversation ne peut pas être nul");
        }
        turns = turns.size() <= MAX_TURNS
                ? List.copyOf(turns)
                : List.copyOf(turns.subList(turns.size() - MAX_TURNS, turns.size()));
    }

    public static ConversationHistory empty() {
        return new ConversationHistory(List.of());
    }
}

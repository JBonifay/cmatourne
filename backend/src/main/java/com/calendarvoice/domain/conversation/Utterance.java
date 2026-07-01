package com.calendarvoice.domain.conversation;

/**
 * Ce que l'utilisateur a dit (texte issu de la reconnaissance vocale).
 */
public record Utterance(String text) {

    public Utterance {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Une prise de parole ne peut pas être vide");
        }
        text = text.trim();
    }
}

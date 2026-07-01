package com.calendarvoice.domain.conversation;

/**
 * Texte produit par la transcription d'un extrait audio.
 * Contrairement à {@link Utterance}, un transcript peut être vide :
 * c'est le cas quand l'extrait ne contenait aucune parole.
 */
public record Transcript(String text) {

    public Transcript {
        text = text == null ? "" : text.trim();
    }

    public boolean isEmpty() {
        return text.isEmpty();
    }
}

package com.calendarvoice.domain.conversation;

/**
 * Audio produit par la synthèse vocale (lecture à voix haute d'une réponse).
 */
public record SpeechAudio(byte[] data, String mediaType) {

    public SpeechAudio {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("L'audio de synthèse ne peut pas être vide");
        }
        if (mediaType == null || mediaType.isBlank()) {
            throw new IllegalArgumentException("Le type de l'audio de synthèse est requis");
        }
        mediaType = mediaType.trim();
    }
}

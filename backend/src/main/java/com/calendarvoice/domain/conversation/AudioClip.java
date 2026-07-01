package com.calendarvoice.domain.conversation;

/**
 * Un extrait audio capturé par le navigateur, à transcrire en texte.
 * Le type MIME (ex. « audio/webm ») dépend du navigateur : il est transmis
 * tel quel au moteur de transcription.
 */
public record AudioClip(byte[] data, String mediaType) {

    public AudioClip {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("L'extrait audio ne peut pas être vide");
        }
        if (mediaType == null || mediaType.isBlank()) {
            throw new IllegalArgumentException("Le type de l'extrait audio est requis");
        }
        mediaType = mediaType.trim();
    }
}

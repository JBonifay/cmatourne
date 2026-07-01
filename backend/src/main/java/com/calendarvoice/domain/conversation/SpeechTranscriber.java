package com.calendarvoice.domain.conversation;

/**
 * Port : transforme un extrait audio en texte (reconnaissance vocale côté serveur,
 * pour fonctionner sur tous les navigateurs).
 */
public interface SpeechTranscriber {

    Transcript transcribe(AudioClip clip);
}

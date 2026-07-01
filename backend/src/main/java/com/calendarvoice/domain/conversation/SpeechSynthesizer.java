package com.calendarvoice.domain.conversation;

/**
 * Port : lit un texte à voix haute (synthèse vocale côté serveur, pour une voix
 * française de qualité identique sur tous les navigateurs).
 */
public interface SpeechSynthesizer {

    SpeechAudio synthesize(String text);
}

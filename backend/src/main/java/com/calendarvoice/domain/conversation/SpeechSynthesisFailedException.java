package com.calendarvoice.domain.conversation;

/**
 * Le moteur de synthèse vocale est indisponible ou a échoué.
 */
public class SpeechSynthesisFailedException extends RuntimeException {

    public SpeechSynthesisFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}

package com.calendarvoice.domain.conversation;

/**
 * Le moteur de transcription est indisponible ou a échoué.
 */
public class TranscriptionFailedException extends RuntimeException {

    public TranscriptionFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}

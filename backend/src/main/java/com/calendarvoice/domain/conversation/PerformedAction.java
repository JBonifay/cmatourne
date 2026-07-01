package com.calendarvoice.domain.conversation;

/**
 * Action que l'assistant a réellement effectuée sur l'agenda pendant son tour.
 */
public record PerformedAction(Kind kind, String summary) {

    public PerformedAction {
        if (kind == null) {
            throw new IllegalArgumentException("Une action doit avoir un type");
        }
        if (summary == null || summary.isBlank()) {
            throw new IllegalArgumentException("Une action doit être décrite");
        }
    }

    public enum Kind {
        APPOINTMENT_SCHEDULED,
        APPOINTMENT_RESCHEDULED,
        APPOINTMENT_CANCELLED
    }
}

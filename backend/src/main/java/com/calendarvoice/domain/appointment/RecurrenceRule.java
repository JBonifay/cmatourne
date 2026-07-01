package com.calendarvoice.domain.appointment;

import java.util.Optional;

/**
 * Règle de répétition d'un rendez-vous. MVP : hebdomadaire uniquement,
 * le jour est porté par le créneau d'ancrage du rendez-vous.
 */
public record RecurrenceRule(Frequency frequency) {

    public enum Frequency {
        WEEKLY
    }

    public RecurrenceRule {
        if (frequency == null) {
            throw new IllegalArgumentException("Une règle de répétition doit avoir une fréquence");
        }
    }

    public static RecurrenceRule weekly() {
        return new RecurrenceRule(Frequency.WEEKLY);
    }

    /**
     * Parse un RRULE iCalendar. Strict à dessein : seul un hebdomadaire simple
     * (FREQ=WEEKLY, BYDAY à un seul jour au plus) est reconnu — toute autre règle
     * (INTERVAL, UNTIL, COUNT, multi-jours, autres fréquences) est non supportée,
     * pour ne jamais réécrire une récurrence qu'on ne sait pas représenter.
     */
    public static Optional<RecurrenceRule> parse(String rrule) {
        if (rrule == null) {
            return Optional.empty();
        }
        String body = rrule.startsWith("RRULE:") ? rrule.substring("RRULE:".length()) : rrule;
        boolean supported = java.util.Arrays.stream(body.split(";"))
                .allMatch(part -> part.equalsIgnoreCase("FREQ=WEEKLY")
                        || part.toUpperCase(java.util.Locale.ROOT).matches("BYDAY=(MO|TU|WE|TH|FR|SA|SU)"));
        boolean weekly = body.toUpperCase(java.util.Locale.ROOT).contains("FREQ=WEEKLY");
        return supported && weekly ? Optional.of(weekly()) : Optional.empty();
    }

    public String rrule() {
        return "RRULE:FREQ=WEEKLY";
    }

    public TimeSlot nextOccurrenceAfter(TimeSlot occurrence) {
        return new TimeSlot(occurrence.start().plusWeeks(1), occurrence.duration());
    }
}

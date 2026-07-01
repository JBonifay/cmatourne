package com.calendarvoice.domain.appointment;

import java.util.UUID;

/**
 * Identifiant opaque : UUID généré en local, id d'événement côté Google Calendar.
 */
public record AppointmentId(String value) {

    public AppointmentId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Un identifiant de rendez-vous ne peut pas être vide");
        }
    }

    public static AppointmentId newId() {
        // sans tirets : reste un id d'événement Google Calendar valide (alphabet base32hex)
        return new AppointmentId(UUID.randomUUID().toString().replace("-", ""));
    }

    public static AppointmentId fromString(String raw) {
        return new AppointmentId(raw);
    }
}

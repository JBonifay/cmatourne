package com.calendarvoice.domain.appointment;

/**
 * Adresse du patient. Donnée sensible : stockée dans l'événement,
 * jamais restituée à voix haute par l'assistant.
 */
public record Address(String value) {

    public Address {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Une adresse ne peut pas être vide");
        }
        value = value.trim();
    }
}

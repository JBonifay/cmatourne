package com.calendarvoice.domain.appointment;

public record EventTitle(String value) {

    public EventTitle {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Un rendez-vous doit avoir un intitulé");
        }
        value = value.trim();
    }
}

package com.calendarvoice.domain.appointment;

/**
 * L'acte de soin à effectuer (prise de sang, pansement, injection...).
 */
public record CareAct(String value) {

    public CareAct {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Un acte de soin ne peut pas être vide");
        }
        value = value.trim();
    }
}

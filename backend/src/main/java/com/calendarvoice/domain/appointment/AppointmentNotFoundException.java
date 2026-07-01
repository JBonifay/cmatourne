package com.calendarvoice.domain.appointment;

public class AppointmentNotFoundException extends RuntimeException {

    public AppointmentNotFoundException(AppointmentId id) {
        super("Rendez-vous introuvable : " + id.value());
    }
}

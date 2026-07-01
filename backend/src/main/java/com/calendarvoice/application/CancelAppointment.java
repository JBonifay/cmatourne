package com.calendarvoice.application;

import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.AppointmentId;
import com.calendarvoice.domain.appointment.AppointmentNotFoundException;

public class CancelAppointment {

    private final Agenda agenda;

    public CancelAppointment(Agenda agenda) {
        this.agenda = agenda;
    }

    /** Annule le rendez-vous (toute la série si l'id est celui d'une série). */
    public Appointment execute(AppointmentId id) {
        Appointment appointment = agenda.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id));
        agenda.delete(id);
        return appointment;
    }
}

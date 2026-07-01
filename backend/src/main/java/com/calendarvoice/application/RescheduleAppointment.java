package com.calendarvoice.application;

import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.AppointmentId;
import com.calendarvoice.domain.appointment.AppointmentNotFoundException;
import com.calendarvoice.domain.appointment.ScheduleConflict;
import com.calendarvoice.domain.appointment.ScheduleConflictException;
import com.calendarvoice.domain.appointment.TimeSlot;

import java.util.List;

public class RescheduleAppointment {

    private final Agenda agenda;
    private final DetectConflicts detectConflicts;
    private final SchedulingLock lock;

    public RescheduleAppointment(Agenda agenda, DetectConflicts detectConflicts, SchedulingLock lock) {
        this.agenda = agenda;
        this.detectConflicts = detectConflicts;
        this.lock = lock;
    }

    public Appointment execute(AppointmentId id, TimeSlot newSlot) {
        // la détection de conflit et l'écriture doivent être atomiques
        synchronized (lock.forCurrentUser()) {
            Appointment appointment = agenda.findById(id)
                    .orElseThrow(() -> new AppointmentNotFoundException(id));
            // sonde immuable : on ne mute l'agrégat qu'une fois le créneau validé
            Appointment candidate = Appointment.restore(
                    id, appointment.title(), newSlot, appointment.recurrence().orElse(null));
            List<ScheduleConflict> conflicts = detectConflicts.execute(candidate);
            if (!conflicts.isEmpty()) {
                throw new ScheduleConflictException(conflicts);
            }
            appointment.rescheduleTo(newSlot);
            agenda.save(appointment);
            return appointment;
        }
    }
}

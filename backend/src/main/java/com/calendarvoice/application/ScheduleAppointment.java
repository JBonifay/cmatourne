package com.calendarvoice.application;

import com.calendarvoice.domain.appointment.Address;
import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.CareAct;
import com.calendarvoice.domain.appointment.EventTitle;
import com.calendarvoice.domain.appointment.RecurrenceRule;
import com.calendarvoice.domain.appointment.ScheduleConflict;
import com.calendarvoice.domain.appointment.ScheduleConflictException;
import com.calendarvoice.domain.appointment.TimeSlot;

import java.util.List;

public class ScheduleAppointment {

    private final Agenda agenda;
    private final DetectConflicts detectConflicts;
    private final SchedulingLock lock;

    public ScheduleAppointment(Agenda agenda, DetectConflicts detectConflicts, SchedulingLock lock) {
        this.agenda = agenda;
        this.detectConflicts = detectConflicts;
        this.lock = lock;
    }

    public Appointment execute(EventTitle title, TimeSlot slot) {
        return execute(title, slot, null);
    }

    public Appointment execute(EventTitle title, TimeSlot slot, RecurrenceRule recurrence) {
        return execute(title, slot, recurrence, null, null);
    }

    public Appointment execute(EventTitle title, TimeSlot slot, RecurrenceRule recurrence,
                               CareAct careAct, Address address) {
        Appointment appointment = (recurrence == null
                ? Appointment.schedule(title, slot)
                : Appointment.scheduleRecurring(title, slot, recurrence))
                .describeCare(careAct, address);
        // la détection de conflit et l'écriture doivent être atomiques
        synchronized (lock.forCurrentUser()) {
            List<ScheduleConflict> conflicts = detectConflicts.execute(appointment);
            if (!conflicts.isEmpty()) {
                throw new ScheduleConflictException(conflicts);
            }
            agenda.save(appointment);
        }
        return appointment;
    }
}

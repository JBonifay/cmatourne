package com.calendarvoice.application;

import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.ScheduleConflict;
import com.calendarvoice.domain.appointment.TimeSlot;

import java.time.ZonedDateTime;
import java.util.List;

public class DetectConflicts {

    /** Au-delà de cet horizon, les conflits d'un rendez-vous récurrent ne sont pas détectés. */
    static final int CONFLICT_HORIZON_WEEKS = 12;

    private final Agenda agenda;

    public DetectConflicts(Agenda agenda) {
        this.agenda = agenda;
    }

    /** Conflits d'un créneau ponctuel (sonde, sans rendez-vous candidat). */
    public List<ScheduleConflict> execute(TimeSlot slot) {
        return agenda.within(slot.start(), slot.end()).stream()
                .filter(appointment -> appointment.occupies(slot))
                .map(ScheduleConflict::with)
                .toList();
    }

    /** Conflits d'un rendez-vous candidat (récurrent ou non) ; le candidat lui-même est exclu par identité. */
    public List<ScheduleConflict> execute(Appointment candidate) {
        ZonedDateTime horizonEnd = candidate.recurrence().isEmpty()
                ? candidate.slot().end()
                : candidate.slot().start().plusWeeks(CONFLICT_HORIZON_WEEKS);
        return agenda.within(candidate.slot().start(), horizonEnd).stream()
                .filter(existing -> existing.conflictsWith(candidate))
                .map(ScheduleConflict::with)
                .toList();
    }
}

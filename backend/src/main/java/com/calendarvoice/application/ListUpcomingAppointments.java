package com.calendarvoice.application;

import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.TimeSlot;

import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.List;

public class ListUpcomingAppointments {

    private final Agenda agenda;

    public ListUpcomingAppointments(Agenda agenda) {
        this.agenda = agenda;
    }

    /** Un rendez-vous et sa prochaine occurrence concrète dans la période demandée. */
    public record UpcomingAppointment(Appointment appointment, TimeSlot nextOccurrence) {
    }

    public List<UpcomingAppointment> execute(ZonedDateTime from, ZonedDateTime to) {
        return agenda.within(from, to).stream()
                // défensif : un adapter peut renvoyer un rendez-vous sans occurrence dans la fenêtre
                .flatMap(appointment -> appointment.occurrencesBetween(from, to).stream().limit(1)
                        .map(occurrence -> new UpcomingAppointment(appointment, occurrence)))
                .sorted(Comparator.comparing(upcoming -> upcoming.nextOccurrence().start()))
                .toList();
    }
}

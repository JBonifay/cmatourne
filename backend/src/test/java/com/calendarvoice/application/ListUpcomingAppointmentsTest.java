package com.calendarvoice.application;

import com.calendarvoice.AbstractUnitTest;
import com.calendarvoice.application.ListUpcomingAppointments.UpcomingAppointment;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.EventTitle;
import com.calendarvoice.domain.appointment.RecurrenceRule;
import com.calendarvoice.domain.appointment.TimeSlot;
import com.calendarvoice.infrastructure.persistence.InMemoryAgenda;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ListUpcomingAppointmentsTest extends AbstractUnitTest {

    ZonedDateTime mardi15h = ZonedDateTime.parse("2026-06-16T15:00:00+02:00[Europe/Paris]");
    InMemoryAgenda agenda = new InMemoryAgenda();
    ListUpcomingAppointments listUpcomingAppointments = new ListUpcomingAppointments(agenda);

    @Test
    void should_returnAppointmentsSortedByStart_withinPeriod() {
        saved("Pansement Monsieur Martin", 3);
        saved("Prise de sang Madame Colette", 1);
        saved("Hors période", 24 * 8);

        List<UpcomingAppointment> upcoming = listUpcomingAppointments.execute(mardi15h, mardi15h.plusDays(7));

        assertThat(upcoming)
                .extracting(u -> u.appointment().title().value())
                .containsExactly("Prise de sang Madame Colette", "Pansement Monsieur Martin");
    }

    @Test
    void should_returnNextOccurrenceInPeriod_forRecurringAppointmentAnchoredInThePast() {
        agenda.save(Appointment.scheduleRecurring(
                new EventTitle("Prise de sang Madame Colette"),
                new TimeSlot(mardi15h.minusWeeks(6), Duration.ofMinutes(30)),
                RecurrenceRule.weekly()));

        List<UpcomingAppointment> upcoming = listUpcomingAppointments.execute(mardi15h, mardi15h.plusDays(7));

        assertThat(upcoming).hasSize(1);
        assertThat(upcoming.getFirst().nextOccurrence().start()).isEqualTo(mardi15h);
    }

    @Test
    void should_returnNothing_whenPeriodIsEmpty() {
        saved("Prise de sang Madame Colette", 1);

        assertThat(listUpcomingAppointments.execute(mardi15h, mardi15h)).isEmpty();
    }

    void saved(String title, int hoursAfterBase) {
        agenda.save(Appointment.schedule(
                new EventTitle(title),
                new TimeSlot(mardi15h.plusHours(hoursAfterBase), Duration.ofMinutes(30))));
    }
}

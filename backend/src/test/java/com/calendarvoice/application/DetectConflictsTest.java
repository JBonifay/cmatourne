package com.calendarvoice.application;

import com.calendarvoice.AbstractUnitTest;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.EventTitle;
import com.calendarvoice.domain.appointment.RecurrenceRule;
import com.calendarvoice.domain.appointment.ScheduleConflict;
import com.calendarvoice.domain.appointment.TimeSlot;
import com.calendarvoice.infrastructure.persistence.InMemoryAgenda;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DetectConflictsTest extends AbstractUnitTest {

    ZonedDateTime mardi15h = ZonedDateTime.parse("2026-06-16T15:00:00+02:00[Europe/Paris]");
    InMemoryAgenda agenda = new InMemoryAgenda();
    DetectConflicts detectConflicts = new DetectConflicts(agenda);
    Appointment priseDeSang = Appointment.schedule(
            new EventTitle("Prise de sang Madame Colette"),
            new TimeSlot(mardi15h, Duration.ofMinutes(30)));

    @Test
    void should_returnConflict_whenSlotOverlapsExistingAppointment() {
        agenda.save(priseDeSang);

        List<ScheduleConflict> conflicts =
                detectConflicts.execute(new TimeSlot(mardi15h.plusMinutes(15), Duration.ofMinutes(30)));

        assertThat(conflicts).containsExactly(ScheduleConflict.with(priseDeSang));
    }

    @Test
    void should_returnNothing_whenSlotIsFree() {
        agenda.save(priseDeSang);

        List<ScheduleConflict> conflicts =
                detectConflicts.execute(new TimeSlot(mardi15h.plusHours(2), Duration.ofMinutes(30)));

        assertThat(conflicts).isEmpty();
    }

    @Test
    void should_ignoreCandidateItself_whenDetectingConflicts() {
        agenda.save(priseDeSang);
        Appointment candidate = Appointment.restore(
                priseDeSang.id(), priseDeSang.title(),
                new TimeSlot(mardi15h.plusMinutes(10), Duration.ofMinutes(30)), null);

        assertThat(detectConflicts.execute(candidate)).isEmpty();
    }

    @Test
    void should_returnConflict_whenRecurringCandidateReachesLaterAppointment() {
        Appointment single = Appointment.schedule(
                new EventTitle("Pansement Monsieur Martin"),
                new TimeSlot(mardi15h.plusWeeks(5), Duration.ofMinutes(30)));
        agenda.save(single);
        Appointment weeklyCandidate = Appointment.scheduleRecurring(
                new EventTitle("Prise de sang Madame Colette"),
                new TimeSlot(mardi15h, Duration.ofMinutes(30)),
                RecurrenceRule.weekly());

        assertThat(detectConflicts.execute(weeklyCandidate))
                .containsExactly(ScheduleConflict.with(single));
    }
}

package com.calendarvoice.domain.appointment;

import com.calendarvoice.AbstractUnitTest;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class AppointmentTest extends AbstractUnitTest {

    ZonedDateTime mardi15h = ZonedDateTime.parse("2026-06-16T15:00:00+02:00[Europe/Paris]");
    TimeSlot slot = new TimeSlot(mardi15h, Duration.ofMinutes(30));
    Appointment appointment = Appointment.schedule(new EventTitle("Prise de sang Madame Colette"), slot);

    @Test
    void should_assignIdentity_whenScheduled() {
        assertThat(appointment.id()).isNotNull();
        assertThat(appointment.title().value()).isEqualTo("Prise de sang Madame Colette");
        assertThat(appointment.slot()).isEqualTo(slot);
    }

    @Test
    void should_moveToNewSlot_whenRescheduled() {
        TimeSlot newSlot = new TimeSlot(mardi15h.plusDays(1), Duration.ofMinutes(30));

        appointment.rescheduleTo(newSlot);

        assertThat(appointment.slot()).isEqualTo(newSlot);
    }

    @Test
    void should_conflict_whenSlotsOverlap() {
        Appointment other = Appointment.schedule(
                new EventTitle("Pansement Monsieur Martin"),
                new TimeSlot(mardi15h.plusMinutes(15), Duration.ofMinutes(30)));

        assertThat(appointment.conflictsWith(other)).isTrue();
    }

    @Test
    void should_notConflict_withItself() {
        assertThat(appointment.conflictsWith(appointment)).isFalse();
    }

    @Test
    void should_notConflict_whenSlotsAreDisjoint() {
        Appointment other = Appointment.schedule(
                new EventTitle("Pansement Monsieur Martin"),
                new TimeSlot(mardi15h.plusHours(2), Duration.ofMinutes(30)));

        assertThat(appointment.conflictsWith(other)).isFalse();
    }

    @Test
    void should_expandWeeklyOccurrences_withinPeriod() {
        Appointment weekly = Appointment.scheduleRecurring(
                new EventTitle("Prise de sang Madame Colette"), slot, RecurrenceRule.weekly());

        assertThat(weekly.occurrencesBetween(mardi15h, mardi15h.plusWeeks(3)))
                .containsExactly(
                        slot,
                        new TimeSlot(mardi15h.plusWeeks(1), Duration.ofMinutes(30)),
                        new TimeSlot(mardi15h.plusWeeks(2), Duration.ofMinutes(30)));
    }

    @Test
    void should_haveSingleOccurrence_whenNotRecurring() {
        assertThat(appointment.occurrencesBetween(mardi15h.minusDays(1), mardi15h.plusWeeks(5)))
                .containsExactly(slot);
    }

    @Test
    void should_occupySlot_onFollowingWeeks_whenWeekly() {
        Appointment weekly = Appointment.scheduleRecurring(
                new EventTitle("Prise de sang Madame Colette"), slot, RecurrenceRule.weekly());

        assertThat(weekly.occupies(new TimeSlot(mardi15h.plusWeeks(4).plusMinutes(15), Duration.ofMinutes(30))))
                .isTrue();
        assertThat(weekly.occupies(new TimeSlot(mardi15h.plusWeeks(4).plusDays(1), Duration.ofMinutes(30))))
                .isFalse();
    }

    @Test
    void should_conflict_whenWeeklyAppointmentReachesSingleAppointment() {
        Appointment weekly = Appointment.scheduleRecurring(
                new EventTitle("Prise de sang Madame Colette"), slot, RecurrenceRule.weekly());
        Appointment single = Appointment.schedule(
                new EventTitle("Pansement Monsieur Martin"),
                new TimeSlot(mardi15h.plusWeeks(3).plusMinutes(10), Duration.ofMinutes(30)));

        assertThat(weekly.conflictsWith(single)).isTrue();
        assertThat(single.conflictsWith(weekly)).isTrue();
    }

    @Test
    void should_notConflict_betweenWeeklyAppointmentsOnDifferentDays() {
        Appointment mardi = Appointment.scheduleRecurring(
                new EventTitle("Prise de sang Madame Colette"), slot, RecurrenceRule.weekly());
        Appointment mercredi = Appointment.scheduleRecurring(
                new EventTitle("Pansement Monsieur Martin"),
                new TimeSlot(mardi15h.plusDays(1), Duration.ofMinutes(30)), RecurrenceRule.weekly());

        assertThat(mardi.conflictsWith(mercredi)).isFalse();
    }

    @Test
    void should_conflict_betweenWeeklyAppointments_atSameWeeklyTime() {
        Appointment first = Appointment.scheduleRecurring(
                new EventTitle("Prise de sang Madame Colette"), slot, RecurrenceRule.weekly());
        Appointment second = Appointment.scheduleRecurring(
                new EventTitle("Pansement Monsieur Martin"),
                new TimeSlot(mardi15h.plusWeeks(2).plusMinutes(15), Duration.ofMinutes(30)),
                RecurrenceRule.weekly());

        assertThat(first.conflictsWith(second)).isTrue();
    }

    @Test
    void should_keepIdentityAndRecurrence_whenRestored() {
        Appointment restored = Appointment.restore(
                appointment.id(), appointment.title(), slot, RecurrenceRule.weekly());

        assertThat(restored.id()).isEqualTo(appointment.id());
        assertThat(restored.recurrence()).contains(RecurrenceRule.weekly());
    }
}

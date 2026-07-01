package com.calendarvoice.application;

import com.calendarvoice.AbstractUnitTest;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.EventTitle;
import com.calendarvoice.domain.appointment.RecurrenceRule;
import com.calendarvoice.domain.appointment.ScheduleConflictException;
import com.calendarvoice.domain.appointment.TimeSlot;
import com.calendarvoice.infrastructure.persistence.InMemoryAgenda;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScheduleAppointmentTest extends AbstractUnitTest {

    ZonedDateTime mardi15h = ZonedDateTime.parse("2026-06-16T15:00:00+02:00[Europe/Paris]");
    InMemoryAgenda agenda = new InMemoryAgenda();
    ScheduleAppointment scheduleAppointment = new ScheduleAppointment(agenda, new DetectConflicts(agenda), () -> agenda);

    @Test
    void should_saveAppointment_whenSlotIsFree() {
        Appointment appointment = scheduleAppointment.execute(
                new EventTitle("Prise de sang Madame Colette"),
                new TimeSlot(mardi15h, Duration.ofMinutes(30)));

        assertThat(agenda.findById(appointment.id())).isPresent();
    }

    @Test
    void should_saveRecurringAppointment_whenWeeklySlotIsFree() {
        Appointment weekly = scheduleAppointment.execute(
                new EventTitle("Prise de sang Madame Colette"),
                new TimeSlot(mardi15h, Duration.ofMinutes(30)),
                RecurrenceRule.weekly());

        assertThat(agenda.findById(weekly.id()).orElseThrow().recurrence()).contains(RecurrenceRule.weekly());
    }

    @Test
    void should_rejectRecurringAppointment_whenALaterWeekIsAlreadyTaken() {
        scheduleAppointment.execute(
                new EventTitle("Pansement Monsieur Martin"),
                new TimeSlot(mardi15h.plusWeeks(4).plusMinutes(10), Duration.ofMinutes(30)));

        assertThatThrownBy(() -> scheduleAppointment.execute(
                new EventTitle("Prise de sang Madame Colette"),
                new TimeSlot(mardi15h, Duration.ofMinutes(30)),
                RecurrenceRule.weekly()))
                .isInstanceOf(ScheduleConflictException.class);
    }

    @Test
    void should_rejectScheduling_whenSlotConflicts() {
        scheduleAppointment.execute(
                new EventTitle("Prise de sang Madame Colette"),
                new TimeSlot(mardi15h, Duration.ofMinutes(30)));

        assertThatThrownBy(() -> scheduleAppointment.execute(
                new EventTitle("Pansement Monsieur Martin"),
                new TimeSlot(mardi15h.plusMinutes(15), Duration.ofMinutes(30))))
                .isInstanceOf(ScheduleConflictException.class)
                .satisfies(e -> assertThat(((ScheduleConflictException) e).conflicts()).hasSize(1));
    }
}

package com.calendarvoice.application;

import com.calendarvoice.AbstractUnitTest;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.AppointmentId;
import com.calendarvoice.domain.appointment.AppointmentNotFoundException;
import com.calendarvoice.domain.appointment.EventTitle;
import com.calendarvoice.domain.appointment.ScheduleConflictException;
import com.calendarvoice.domain.appointment.TimeSlot;
import com.calendarvoice.infrastructure.persistence.InMemoryAgenda;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RescheduleAppointmentTest extends AbstractUnitTest {

    ZonedDateTime mardi15h = ZonedDateTime.parse("2026-06-16T15:00:00+02:00[Europe/Paris]");
    InMemoryAgenda agenda = new InMemoryAgenda();
    RescheduleAppointment rescheduleAppointment = new RescheduleAppointment(agenda, new DetectConflicts(agenda), () -> agenda);
    Appointment priseDeSang = saved("Prise de sang Madame Colette", 0);

    @Test
    void should_moveAppointment_whenNewSlotIsFree() {
        TimeSlot mercredi = new TimeSlot(mardi15h.plusDays(1), Duration.ofMinutes(30));

        rescheduleAppointment.execute(priseDeSang.id(), mercredi);

        assertThat(agenda.findById(priseDeSang.id()).orElseThrow().slot()).isEqualTo(mercredi);
    }

    @Test
    void should_allowRescheduling_overItsOwnSlot() {
        TimeSlot shiftedByTenMinutes = new TimeSlot(mardi15h.plusMinutes(10), Duration.ofMinutes(30));

        rescheduleAppointment.execute(priseDeSang.id(), shiftedByTenMinutes);

        assertThat(agenda.findById(priseDeSang.id()).orElseThrow().slot()).isEqualTo(shiftedByTenMinutes);
    }

    @Test
    void should_reject_whenNewSlotConflictsWithAnotherAppointment() {
        Appointment pansement = saved("Pansement Monsieur Martin", 2);

        assertThatThrownBy(() -> rescheduleAppointment.execute(priseDeSang.id(), pansement.slot()))
                .isInstanceOf(ScheduleConflictException.class);
    }

    @Test
    void should_fail_whenAppointmentIsUnknown() {
        assertThatThrownBy(() -> rescheduleAppointment.execute(
                AppointmentId.newId(), new TimeSlot(mardi15h.plusDays(1), Duration.ofMinutes(30))))
                .isInstanceOf(AppointmentNotFoundException.class);
    }

    Appointment saved(String title, int hoursAfterBase) {
        Appointment appointment = Appointment.schedule(
                new EventTitle(title),
                new TimeSlot(mardi15h.plusHours(hoursAfterBase), Duration.ofMinutes(30)));
        agenda.save(appointment);
        return appointment;
    }
}

package com.calendarvoice.application;

import com.calendarvoice.AbstractUnitTest;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.AppointmentId;
import com.calendarvoice.domain.appointment.AppointmentNotFoundException;
import com.calendarvoice.domain.appointment.EventTitle;
import com.calendarvoice.domain.appointment.TimeSlot;
import com.calendarvoice.infrastructure.persistence.InMemoryAgenda;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CancelAppointmentTest extends AbstractUnitTest {

    ZonedDateTime mardi15h = ZonedDateTime.parse("2026-06-16T15:00:00+02:00[Europe/Paris]");
    InMemoryAgenda agenda = new InMemoryAgenda();
    CancelAppointment cancelAppointment = new CancelAppointment(agenda);

    @Test
    void should_removeAppointment_whenItExists() {
        Appointment appointment = Appointment.schedule(
                new EventTitle("Prise de sang Madame Colette"),
                new TimeSlot(mardi15h, Duration.ofMinutes(30)));
        agenda.save(appointment);

        Appointment cancelled = cancelAppointment.execute(appointment.id());

        assertThat(cancelled.title().value()).isEqualTo("Prise de sang Madame Colette");
        assertThat(agenda.findById(appointment.id())).isEmpty();
    }

    @Test
    void should_fail_whenAppointmentIsUnknown() {
        assertThatThrownBy(() -> cancelAppointment.execute(AppointmentId.newId()))
                .isInstanceOf(AppointmentNotFoundException.class);
    }
}

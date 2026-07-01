package com.calendarvoice.infrastructure.web;

import com.calendarvoice.AbstractE2eTest;
import com.calendarvoice.application.ScheduleAppointment;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.EventTitle;
import com.calendarvoice.domain.appointment.TimeSlot;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.ZonedDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AppointmentControllerE2eTest extends AbstractE2eTest {

    @Autowired
    ScheduleAppointment scheduleAppointment;

    ZonedDateTime mardi15h = ZonedDateTime.now().plusDays(3).withHour(15).withMinute(0).withSecond(0).withNano(0);

    @Test
    void should_listAppointment_withinRequestedPeriod() throws Exception {
        Appointment appointment = scheduleAppointment.execute(
                new EventTitle("Prise de sang Madame Colette"),
                new TimeSlot(mardi15h, Duration.ofMinutes(30)));

        mockMvc.perform(get("/api/appointments")
                        .param("from", mardi15h.minusHours(1).toOffsetDateTime().toString())
                        .param("to", mardi15h.plusHours(1).toOffsetDateTime().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')].title".formatted(appointment.id().value()))
                        .value("Prise de sang Madame Colette"));
    }

    @Test
    void should_returnEmptyList_whenPeriodHasNoAppointment() throws Exception {
        mockMvc.perform(get("/api/appointments")
                        .param("from", mardi15h.plusYears(1).toOffsetDateTime().toString())
                        .param("to", mardi15h.plusYears(1).plusDays(1).toOffsetDateTime().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}

package com.calendarvoice.infrastructure.web.dto;

import com.calendarvoice.application.ListUpcomingAppointments.UpcomingAppointment;

import java.time.ZonedDateTime;

public record AppointmentResponse(String id, String title, ZonedDateTime start, ZonedDateTime end, boolean recurring) {

    public static AppointmentResponse from(UpcomingAppointment upcoming) {
        return new AppointmentResponse(
                upcoming.appointment().id().value(),
                upcoming.appointment().title().value(),
                upcoming.nextOccurrence().start(),
                upcoming.nextOccurrence().end(),
                upcoming.appointment().recurrence().isPresent());
    }
}

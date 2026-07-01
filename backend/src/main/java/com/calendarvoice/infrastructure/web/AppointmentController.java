package com.calendarvoice.infrastructure.web;

import com.calendarvoice.application.ListUpcomingAppointments;
import com.calendarvoice.infrastructure.web.dto.AppointmentResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.ZonedDateTime;
import java.util.List;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final ListUpcomingAppointments listUpcomingAppointments;

    public AppointmentController(ListUpcomingAppointments listUpcomingAppointments) {
        this.listUpcomingAppointments = listUpcomingAppointments;
    }

    @GetMapping
    public List<AppointmentResponse> upcoming(
            @RequestParam(required = false) @DateTimeFormat(iso = DATE_TIME) ZonedDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE_TIME) ZonedDateTime to) {
        ZonedDateTime start = from != null ? from : ZonedDateTime.now();
        ZonedDateTime end = to != null ? to : start.plusDays(30);
        return listUpcomingAppointments.execute(start, end).stream()
                .map(AppointmentResponse::from)
                .toList();
    }
}

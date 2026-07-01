package com.calendarvoice.infrastructure.web;

import com.calendarvoice.infrastructure.google.GoogleCalendarDirectory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Choix du calendrier cible (« Famille », « Travail »...). En mode démo
 * (agenda in-memory), un unique calendrier fictif est exposé.
 */
@RestController
@RequestMapping("/api/calendars")
public class CalendarController {

    public record CalendarResponse(String id, String name, boolean primary, boolean selected) {
    }

    public record SelectCalendarRequest(@NotBlank String id) {
    }

    private final ObjectProvider<GoogleCalendarDirectory> directory;

    public CalendarController(ObjectProvider<GoogleCalendarDirectory> directory) {
        this.directory = directory;
    }

    @GetMapping
    public List<CalendarResponse> calendars() {
        GoogleCalendarDirectory google = directory.getIfAvailable();
        if (google == null) {
            return List.of(new CalendarResponse("primary", "Agenda de démonstration", true, true));
        }
        String selectedId = google.selectedId();
        return google.calendars().stream()
                .map(calendar -> new CalendarResponse(
                        calendar.id(), calendar.name(), calendar.primary(), calendar.id().equals(selectedId)))
                .toList();
    }

    @PutMapping("/selected")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void select(@Valid @RequestBody SelectCalendarRequest request) {
        GoogleCalendarDirectory google = directory.getIfAvailable();
        if (google != null) {
            google.select(request.id());
        }
    }
}

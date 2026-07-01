package com.calendarvoice.infrastructure.google;

import com.google.api.services.calendar.model.CalendarListEntry;

import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Les calendriers du compte Google de l'utilisateur (« Famille », « Travail »...)
 * sur lesquels l'application peut écrire, et celui qu'il a choisi de cibler.
 */
public class GoogleCalendarDirectory {

    private static final Set<String> WRITABLE_ROLES = Set.of("owner", "writer");

    public record CalendarRef(String id, String name, boolean primary) {
    }

    private final GoogleCalendarClients clients;
    private final SelectedCalendar selected;

    public GoogleCalendarDirectory(GoogleCalendarClients clients, SelectedCalendar selected) {
        this.clients = clients;
        this.selected = selected;
    }

    public List<CalendarRef> calendars() {
        try {
            return clients.forCurrentUser().calendarList().list().execute().getItems().stream()
                    .filter(entry -> WRITABLE_ROLES.contains(entry.getAccessRole()))
                    .map(GoogleCalendarDirectory::toRef)
                    .toList();
        } catch (IOException e) {
            throw new CalendarAccessException("Échec de lecture de la liste des calendriers Google", e);
        }
    }

    public void select(String calendarId) {
        boolean known = calendars().stream().anyMatch(calendar -> calendar.id().equals(calendarId));
        if (!known) {
            throw new IllegalArgumentException("Calendrier inconnu ou non modifiable : " + calendarId);
        }
        selected.select(calendarId);
    }

    public String selectedId() {
        String id = selected.id();
        if (!SelectedCalendar.DEFAULT_CALENDAR.equals(id)) {
            return id;
        }
        // « primary » est un alias : on le résout vers l'id réel pour le marquage « selected »
        return calendars().stream()
                .filter(CalendarRef::primary)
                .map(CalendarRef::id)
                .findFirst()
                .orElse(id);
    }

    private static CalendarRef toRef(CalendarListEntry entry) {
        return new CalendarRef(
                entry.getId(),
                entry.getSummaryOverride() != null ? entry.getSummaryOverride() : entry.getSummary(),
                Boolean.TRUE.equals(entry.getPrimary()));
    }
}

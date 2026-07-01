package com.calendarvoice.infrastructure.google;

import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.Address;
import com.calendarvoice.domain.appointment.AppointmentId;
import com.calendarvoice.domain.appointment.CareAct;
import com.calendarvoice.domain.appointment.EventTitle;
import com.calendarvoice.domain.appointment.RecurrenceRule;
import com.calendarvoice.domain.appointment.TimeSlot;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Adapter Agenda sur le calendrier Google choisi par l'utilisateur connecté.
 * Rien n'est stocké côté application : Google Calendar est la seule source de vérité.
 */
public class GoogleCalendarAgenda implements Agenda {

    private final GoogleCalendarClients clients;
    private final SelectedCalendar selectedCalendar;
    private final ZoneId timezone;

    public GoogleCalendarAgenda(GoogleCalendarClients clients, SelectedCalendar selectedCalendar, ZoneId timezone) {
        this.clients = clients;
        this.selectedCalendar = selectedCalendar;
        this.timezone = timezone;
    }

    @Override
    public void save(Appointment appointment) {
        Event event = toEvent(appointment);
        try {
            // patch et non update : ne touche que titre/horaire/récurrence connue,
            // préserve description, invités, rappels, et les récurrences non supportées
            clients.forCurrentUser().events()
                    .patch(selectedCalendar.id(), appointment.id().value(), event)
                    .execute();
        } catch (GoogleJsonResponseException e) {
            if (e.getStatusCode() != 404) {
                throw new CalendarAccessException("Échec de mise à jour de l'événement Google", e);
            }
            insert(event.setId(appointment.id().value()));
        } catch (IOException e) {
            throw new CalendarAccessException("Échec d'accès à Google Calendar", e);
        }
    }

    @Override
    public Optional<Appointment> findById(AppointmentId id) {
        try {
            Event event = clients.forCurrentUser().events().get(selectedCalendar.id(), id.value()).execute();
            return "cancelled".equals(event.getStatus()) ? Optional.empty() : toAppointment(event);
        } catch (GoogleJsonResponseException e) {
            if (e.getStatusCode() == 404 || e.getStatusCode() == 410) {
                return Optional.empty();
            }
            throw new CalendarAccessException("Échec de lecture de l'événement Google", e);
        } catch (IOException e) {
            throw new CalendarAccessException("Échec d'accès à Google Calendar", e);
        }
    }

    @Override
    public List<Appointment> within(ZonedDateTime from, ZonedDateTime to) {
        try {
            // singleEvents=true : Google expanse lui-même TOUTES les récurrences
            // (quotidienne, mensuelle, bimensuelle...) en occurrences concrètes —
            // la détection de conflits reste juste même pour les règles qu'on ne modélise pas
            Calendar calendar = clients.forCurrentUser();
            List<Appointment> appointments = new java.util.ArrayList<>();
            String pageToken = null;
            do {
                var page = calendar.events().list(selectedCalendar.id())
                        .setTimeMin(new DateTime(from.toInstant().toEpochMilli()))
                        .setTimeMax(new DateTime(to.toInstant().toEpochMilli()))
                        .setSingleEvents(true)
                        .setMaxResults(250)
                        .setPageToken(pageToken)
                        .execute();
                page.getItems().stream()
                        .filter(event -> !"cancelled".equals(event.getStatus()))
                        .map(this::toAppointment)
                        .flatMap(Optional::stream)
                        .forEach(appointments::add);
                pageToken = page.getNextPageToken();
            } while (pageToken != null);
            return List.copyOf(appointments);
        } catch (IOException e) {
            throw new CalendarAccessException("Échec de lecture de Google Calendar", e);
        }
    }

    @Override
    public void delete(AppointmentId id) {
        try {
            clients.forCurrentUser().events().delete(selectedCalendar.id(), id.value()).execute();
        } catch (GoogleJsonResponseException e) {
            // déjà supprimé/annulé : l'intention est satisfaite
            if (e.getStatusCode() != 404 && e.getStatusCode() != 410) {
                throw new CalendarAccessException("Échec de suppression de l'événement Google", e);
            }
        } catch (IOException e) {
            throw new CalendarAccessException("Échec d'accès à Google Calendar", e);
        }
    }

    private void insert(Event event) {
        try {
            clients.forCurrentUser().events().insert(selectedCalendar.id(), event).execute();
        } catch (IOException e) {
            throw new CalendarAccessException("Échec de création de l'événement Google", e);
        }
    }


    private Event toEvent(Appointment appointment) {
        Event event = new Event()
                .setSummary(appointment.title().value())
                .setStart(eventDateTime(appointment.slot().start()))
                .setEnd(eventDateTime(appointment.slot().end()));
        appointment.recurrence().ifPresent(rule -> event.setRecurrence(List.of(rule.rrule())));
        // champs absents = préservés par patch (un déplacement ne touche ni au soin ni à l'adresse)
        appointment.careAct().ifPresent(act -> event.setDescription(act.value()));
        appointment.address().ifPresent(address -> event.setLocation(address.value()));
        return event;
    }

    private EventDateTime eventDateTime(ZonedDateTime moment) {
        return new EventDateTime()
                .setDateTime(new DateTime(moment.toInstant().toEpochMilli()))
                .setTimeZone(timezone.getId());
    }

    /**
     * Vide pour les événements non mappables (journée entière, sans titre).
     * Les occurrences expansées (singleEvents=true) sont reconstituées SANS règle de
     * récurrence : chaque occurrence est un créneau concret ; déplacer son id ne déplace
     * que cette occurrence (Google crée une exception dans la série).
     */
    private Optional<Appointment> toAppointment(Event event) {
        if (event.getStart() == null || event.getStart().getDateTime() == null
                || event.getEnd() == null || event.getEnd().getDateTime() == null
                || event.getSummary() == null || event.getSummary().isBlank()) {
            return Optional.empty();
        }
        ZonedDateTime start = Instant.ofEpochMilli(event.getStart().getDateTime().getValue()).atZone(timezone);
        ZonedDateTime end = Instant.ofEpochMilli(event.getEnd().getDateTime().getValue()).atZone(timezone);
        TimeSlot slot = new TimeSlot(start, Duration.between(start, end));
        CareAct careAct = event.getDescription() == null || event.getDescription().isBlank()
                ? null : new CareAct(event.getDescription());
        Address address = event.getLocation() == null || event.getLocation().isBlank()
                ? null : new Address(event.getLocation());
        if (event.getRecurringEventId() != null) {
            return Optional.of(Appointment.restoreOccurrenceOf(
                    AppointmentId.fromString(event.getRecurringEventId()),
                    AppointmentId.fromString(event.getId()),
                    new EventTitle(event.getSummary()),
                    slot)
                    .describeCare(careAct, address));
        }
        RecurrenceRule rule = Optional.ofNullable(event.getRecurrence()).stream()
                .flatMap(List::stream)
                .map(RecurrenceRule::parse)
                .flatMap(Optional::stream)
                .findFirst()
                .orElse(null);
        return Optional.of(Appointment.restore(
                AppointmentId.fromString(event.getId()),
                new EventTitle(event.getSummary()),
                slot,
                rule)
                .describeCare(careAct, address));
    }
}

package com.calendarvoice.domain.appointment;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Racine d'agrégat : tout accès à un rendez-vous passe par elle.
 */
public class Appointment {

    private final AppointmentId id;
    private final EventTitle title;
    private TimeSlot slot;
    private Optional<RecurrenceRule> recurrence;
    private final Optional<AppointmentId> seriesId;
    private Optional<CareAct> careAct = Optional.empty();
    private Optional<Address> address = Optional.empty();

    private Appointment(AppointmentId id, EventTitle title, TimeSlot slot,
                        Optional<RecurrenceRule> recurrence, Optional<AppointmentId> seriesId) {
        this.id = id;
        this.title = title;
        this.slot = slot;
        this.recurrence = recurrence;
        this.seriesId = seriesId;
    }

    public static Appointment schedule(EventTitle title, TimeSlot slot) {
        return new Appointment(AppointmentId.newId(), title, slot, Optional.empty(), Optional.empty());
    }

    public static Appointment scheduleRecurring(EventTitle title, TimeSlot slot, RecurrenceRule rule) {
        return new Appointment(AppointmentId.newId(), title, slot, Optional.of(rule), Optional.empty());
    }

    /** Reconstitution depuis un système externe (Google Calendar, ...). */
    public static Appointment restore(AppointmentId id, EventTitle title, TimeSlot slot, RecurrenceRule rule) {
        return new Appointment(id, title, slot, Optional.ofNullable(rule), Optional.empty());
    }

    /** Reconstitution d'une occurrence appartenant à une série récurrente. */
    public static Appointment restoreOccurrenceOf(AppointmentId seriesId, AppointmentId id,
                                                  EventTitle title, TimeSlot slot) {
        return new Appointment(id, title, slot, Optional.empty(), Optional.of(seriesId));
    }

    public void rescheduleTo(TimeSlot newSlot) {
        this.slot = newSlot;
    }

    /** Précise le soin à effectuer et où se rendre (l'un et l'autre facultatifs). */
    public Appointment describeCare(CareAct act, Address patientAddress) {
        this.careAct = Optional.ofNullable(act);
        this.address = Optional.ofNullable(patientAddress);
        return this;
    }

    /** Les occurrences (créneaux concrets) chevauchant la période [from, to). */
    public List<TimeSlot> occurrencesBetween(ZonedDateTime from, ZonedDateTime to) {
        if (recurrence.isEmpty()) {
            return overlapsWindow(slot, from, to) ? List.of(slot) : List.of();
        }
        RecurrenceRule rule = recurrence.get();
        List<TimeSlot> occurrences = new ArrayList<>();
        TimeSlot occurrence = slot;
        while (occurrence.start().isBefore(to)) {
            if (overlapsWindow(occurrence, from, to)) {
                occurrences.add(occurrence);
            }
            occurrence = rule.nextOccurrenceAfter(occurrence);
        }
        return List.copyOf(occurrences);
    }

    /** Une occurrence de ce rendez-vous chevauche-t-elle le créneau donné ? */
    public boolean occupies(TimeSlot candidate) {
        return occurrencesBetween(candidate.start(), candidate.end()).stream()
                .anyMatch(candidate::overlaps);
    }

    public boolean conflictsWith(Appointment other) {
        if (id.equals(other.id)) {
            return false;
        }
        if (recurrence.isEmpty()) {
            return other.occupies(slot);
        }
        if (other.recurrence.isEmpty()) {
            return occupies(other.slot);
        }
        // deux hebdomadaires : il suffit de comparer leurs occurrences sur deux semaines
        // à partir de l'ancrage le plus tardif
        ZonedDateTime from = slot.start().isAfter(other.slot.start()) ? slot.start() : other.slot.start();
        return occurrencesBetween(from.minusWeeks(1), from.plusWeeks(2)).stream()
                .anyMatch(other::occupies);
    }

    private static boolean overlapsWindow(TimeSlot occurrence, ZonedDateTime from, ZonedDateTime to) {
        return occurrence.start().isBefore(to) && from.isBefore(occurrence.end());
    }

    public AppointmentId id() {
        return id;
    }

    public EventTitle title() {
        return title;
    }

    public TimeSlot slot() {
        return slot;
    }

    public Optional<RecurrenceRule> recurrence() {
        return recurrence;
    }

    /** Présent quand ce rendez-vous est une occurrence d'une série récurrente. */
    public Optional<AppointmentId> seriesId() {
        return seriesId;
    }

    public Optional<CareAct> careAct() {
        return careAct;
    }

    public Optional<Address> address() {
        return address;
    }
}

package com.calendarvoice.infrastructure.persistence;

import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.appointment.Appointment;
import com.calendarvoice.domain.appointment.AppointmentId;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adapter par défaut : agenda en mémoire, permet de démarrer sans Google OAuth.
 */
public class InMemoryAgenda implements Agenda {

    private final Map<AppointmentId, Appointment> appointments = new ConcurrentHashMap<>();

    @Override
    public void save(Appointment appointment) {
        appointments.put(appointment.id(), appointment);
    }

    @Override
    public Optional<Appointment> findById(AppointmentId id) {
        return Optional.ofNullable(appointments.get(id));
    }

    @Override
    public List<Appointment> within(ZonedDateTime from, ZonedDateTime to) {
        return appointments.values().stream()
                .filter(appointment -> !appointment.occurrencesBetween(from, to).isEmpty())
                .toList();
    }

    @Override
    public void delete(AppointmentId id) {
        appointments.remove(id);
    }

    public void clear() {
        appointments.clear();
    }
}

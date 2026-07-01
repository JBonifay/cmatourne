package com.calendarvoice.domain.appointment;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Port : le repository de l'agrégat Appointment (un seul repository par racine d'agrégat).
 */
public interface Agenda {

    void save(Appointment appointment);

    Optional<Appointment> findById(AppointmentId id);

    List<Appointment> within(ZonedDateTime from, ZonedDateTime to);

    void delete(AppointmentId id);
}

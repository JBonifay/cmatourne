package com.calendarvoice.domain.appointment;

/**
 * Conflit entre un créneau demandé et un rendez-vous existant.
 */
public record ScheduleConflict(AppointmentId appointmentId, EventTitle title, TimeSlot slot) {

    public static ScheduleConflict with(Appointment appointment) {
        return new ScheduleConflict(appointment.id(), appointment.title(), appointment.slot());
    }
}

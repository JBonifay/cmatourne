package com.calendarvoice.domain.appointment;

import java.util.List;

public class ScheduleConflictException extends RuntimeException {

    private final transient List<ScheduleConflict> conflicts;

    public ScheduleConflictException(List<ScheduleConflict> conflicts) {
        super("Le créneau demandé entre en conflit avec " + conflicts.size() + " rendez-vous existant(s)");
        this.conflicts = List.copyOf(conflicts);
    }

    public List<ScheduleConflict> conflicts() {
        return conflicts;
    }
}

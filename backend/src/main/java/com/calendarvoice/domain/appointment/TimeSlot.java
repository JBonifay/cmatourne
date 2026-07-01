package com.calendarvoice.domain.appointment;

import java.time.Duration;
import java.time.ZonedDateTime;

public record TimeSlot(ZonedDateTime start, Duration duration) {

    public TimeSlot {
        if (start == null) {
            throw new IllegalArgumentException("Un créneau doit avoir un début");
        }
        if (duration == null || duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Un créneau doit avoir une durée strictement positive");
        }
    }

    public ZonedDateTime end() {
        return start.plus(duration);
    }

    public boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end()) && other.start.isBefore(end());
    }
}

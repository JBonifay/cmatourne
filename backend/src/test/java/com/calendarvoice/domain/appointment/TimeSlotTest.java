package com.calendarvoice.domain.appointment;

import com.calendarvoice.AbstractUnitTest;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeSlotTest extends AbstractUnitTest {

    ZonedDateTime mardi15h = ZonedDateTime.parse("2026-06-16T15:00:00+02:00[Europe/Paris]");

    @Test
    void should_computeEnd_fromStartAndDuration() {
        TimeSlot slot = new TimeSlot(mardi15h, Duration.ofMinutes(30));

        assertThat(slot.end()).isEqualTo(mardi15h.plusMinutes(30));
    }

    @Test
    void should_overlap_whenSlotsShareTime() {
        TimeSlot slot = new TimeSlot(mardi15h, Duration.ofMinutes(30));
        TimeSlot overlapping = new TimeSlot(mardi15h.plusMinutes(15), Duration.ofMinutes(30));

        assertThat(slot.overlaps(overlapping)).isTrue();
        assertThat(overlapping.overlaps(slot)).isTrue();
    }

    @Test
    void should_notOverlap_whenSlotsAreBackToBack() {
        TimeSlot slot = new TimeSlot(mardi15h, Duration.ofMinutes(30));
        TimeSlot next = new TimeSlot(mardi15h.plusMinutes(30), Duration.ofMinutes(30));

        assertThat(slot.overlaps(next)).isFalse();
    }

    @Test
    void should_reject_nonPositiveDuration() {
        assertThatThrownBy(() -> new TimeSlot(mardi15h, Duration.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void should_reject_missingStart() {
        assertThatThrownBy(() -> new TimeSlot(null, Duration.ofMinutes(30)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

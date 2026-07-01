package com.calendarvoice.domain.appointment;

import com.calendarvoice.AbstractUnitTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecurrenceRuleTest extends AbstractUnitTest {

    @Test
    void should_produceWeeklyRrule() {
        assertThat(RecurrenceRule.weekly().rrule()).isEqualTo("RRULE:FREQ=WEEKLY");
    }

    @Test
    void should_parseWeeklyRrule_withOrWithoutByDay() {
        assertThat(RecurrenceRule.parse("RRULE:FREQ=WEEKLY")).contains(RecurrenceRule.weekly());
        assertThat(RecurrenceRule.parse("FREQ=WEEKLY;BYDAY=TU")).contains(RecurrenceRule.weekly());
    }

    @Test
    void should_rejectUnsupportedRrule() {
        assertThat(RecurrenceRule.parse("RRULE:FREQ=DAILY")).isEmpty();
        assertThat(RecurrenceRule.parse(null)).isEmpty();
    }

    @Test
    void should_rejectWeeklyVariants_thatItCannotRepresent() {
        assertThat(RecurrenceRule.parse("RRULE:FREQ=WEEKLY;INTERVAL=2")).isEmpty();
        assertThat(RecurrenceRule.parse("RRULE:FREQ=WEEKLY;BYDAY=MO,WE")).isEmpty();
        assertThat(RecurrenceRule.parse("RRULE:FREQ=WEEKLY;UNTIL=20261231T000000Z")).isEmpty();
    }
}

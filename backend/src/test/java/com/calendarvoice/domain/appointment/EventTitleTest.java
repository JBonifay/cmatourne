package com.calendarvoice.domain.appointment;

import com.calendarvoice.AbstractUnitTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventTitleTest extends AbstractUnitTest {

    @Test
    void should_keepTrimmedValue_whenTitleIsValid() {
        EventTitle title = new EventTitle("  Prise de sang Madame Colette  ");

        assertThat(title.value()).isEqualTo("Prise de sang Madame Colette");
    }

    @Test
    void should_reject_blankTitle() {
        assertThatThrownBy(() -> new EventTitle("   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void should_reject_missingTitle() {
        assertThatThrownBy(() -> new EventTitle(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

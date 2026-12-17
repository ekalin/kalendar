package com.github.ekalin.kalendar.widget;

import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static com.google.common.truth.Truth.assertThat;

public class DayHeaderTest {
    private final ZoneId zone = ZoneId.systemDefault();

    @Test
    public void isCurrent_forToday_returnsTrue() {
        DayHeader dayHeader = new DayHeader(ZonedDateTime.now(), zone);

        assertThat(dayHeader.isCurrent()).isTrue();
    }

    @Test
    public void isCurrent_forFutureDay_returnsFalse() {
        DayHeader dayHeader = new DayHeader(ZonedDateTime.now().plusDays(5), zone);

        assertThat(dayHeader.isCurrent()).isFalse();
    }
}

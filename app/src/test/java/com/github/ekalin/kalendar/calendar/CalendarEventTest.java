package com.github.ekalin.kalendar.calendar;

import com.github.ekalin.kalendar.prefs.InstanceSettings;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static com.google.common.truth.Truth.assertThat;

public class CalendarEventTest {
    @Test
    public void allDayEventsAreStoredWithTimeInUTC() {
        // Timestamps returned for an all day event on Dec 11 2026
        long startMillis = 1796947200000L; // Dec 11 2026 00:00:00 UTC
        long endMillis = 1797033600000L; // Dec 12 2026 00:00:00 UTC

        // Time zone ahead of UTC
        ZoneId zoneParis = ZoneId.of("Europe/Paris");
        CalendarEvent event1 = new CalendarEvent(Mockito.mock(InstanceSettings.class), zoneParis, true);
        event1.setStartMillis(startMillis);
        event1.setEndMillis(endMillis);
        assertThat(event1.getStartDate()).isEqualTo(ZonedDateTime.of(2026, 12, 11, 0, 0, 0, 0, zoneParis));
        assertThat(event1.getStartMillis()).isEqualTo(startMillis);
        assertThat(event1.getEndDate()).isEqualTo(ZonedDateTime.of(2026, 12, 12, 0, 0, 0, 0, zoneParis));
        assertThat(event1.getEndMillis()).isEqualTo(endMillis);

        // Time zone behind UTC
        ZoneId zoneSaoPaulo = ZoneId.of("America/Sao_Paulo");
        CalendarEvent event2 = new CalendarEvent(Mockito.mock(InstanceSettings.class), zoneSaoPaulo, true);
        event2.setStartMillis(startMillis);
        event2.setEndMillis(endMillis);
        assertThat(event2.getStartDate()).isEqualTo(ZonedDateTime.of(2026, 12, 11, 0, 0, 0, 0, zoneSaoPaulo));
        assertThat(event2.getStartMillis()).isEqualTo(startMillis);
        assertThat(event2.getEndDate()).isEqualTo(ZonedDateTime.of(2026, 12, 12, 0, 0, 0, 0, zoneSaoPaulo));
        assertThat(event2.getEndMillis()).isEqualTo(endMillis);
    }

    /*
     * See https://github.com/plusonelabs/calendar-widget/issues/186
     * In 2018/11/04 at local 00:00 (midnight) DST started, so at 00:00 clocks jump to 01:00
     * This is not a problem anymore with java.time - creating the ZonedDateTime at 00:00 automatically converts the
     * time to 01:00 (unlike with joda time). This test is just kept to show that no exception regarding invalid
     * time is thrown.
     */
    @Test
    public void dstJumpTest() {
        ZonedDateTime startDt = ZonedDateTime.of(2018, 11, 4, 0, 0, 0, 0, ZoneOffset.UTC);
        long startMillis = startDt.toInstant().toEpochMilli();

        ZoneId zoneSaoPaulo = ZoneId.of("America/Sao_Paulo");
        CalendarEvent event = new CalendarEvent(Mockito.mock(InstanceSettings.class), zoneSaoPaulo, true);
        event.setStartMillis(startMillis);
        assertThat(event.getStartDate()).isEqualTo(ZonedDateTime.of(2018, 11, 4, 1, 0, 0, 0, zoneSaoPaulo));
        assertThat(event.getStartMillis()).isEqualTo(startMillis);
    }
}

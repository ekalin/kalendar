package com.github.ekalin.kalendar.widget;

import android.content.Context;
import com.github.ekalin.kalendar.calendar.CalendarEvent;
import com.github.ekalin.kalendar.prefs.InstanceSettings;
import com.github.ekalin.kalendar.util.DateUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static com.google.common.truth.Truth.assertThat;

public class CalendarEntry_TimesTest {
    private final Context context = Mockito.mock(Context.class);
    private final int widgetId = 1;
    private final InstanceSettings settings = Mockito.mock(InstanceSettings.class);
    private final ZoneId zone = ZoneId.systemDefault();
    private ZonedDateTime now;

    @Before
    public void setupDateTime() {
        now = ZonedDateTime.of(2019, 8, 10, 12, 0, 0, 0, zone);
        DateUtil.setNow(now);
    }

    @Test
    public void isCurrent_forCurrentEvent_returnsTrue() {
        CalendarEvent event = new CalendarEvent(settings, zone, false);
        event.setStartMillis(now.minusHours(1).toInstant().toEpochMilli());
        event.setEndMillis(now.plusMinutes(10).toInstant().toEpochMilli());
        CalendarEntry calendarEntry = CalendarEntry.fromEvent(event, event.getStartDate());

        assertThat(calendarEntry.isCurrent()).isTrue();
    }

    @Test
    public void isCurrent_forPastEvent_returnsFalse() {
        CalendarEvent event = new CalendarEvent(settings, zone, false);
        event.setStartMillis(now.minusHours(2).toInstant().toEpochMilli());
        event.setEndMillis(now.minusHours(1).toInstant().toEpochMilli());
        CalendarEntry calendarEntry = CalendarEntry.fromEvent(event, event.getStartDate());

        assertThat(calendarEntry.isCurrent()).isFalse();
    }

    @Test
    public void isCurrent_forFutureEvent_returnsFalse() {
        CalendarEvent event = new CalendarEvent(settings, zone, false);
        event.setStartMillis(now.plusSeconds(10).toInstant().toEpochMilli());
        event.setEndMillis(now.plusMinutes(15).toInstant().toEpochMilli());
        CalendarEntry calendarEntry = CalendarEntry.fromEvent(event, event.getStartDate());

        assertThat(calendarEntry.isCurrent()).isFalse();
    }

    @Test
    public void isCurrent_forAllDayEventToday_returnsTrue() {
        CalendarEvent event = new CalendarEvent(settings, zone, true);
        ZonedDateTime start = ZonedDateTime.of(now.toLocalDate(), LocalTime.MIDNIGHT, ZoneOffset.UTC);
        event.setStartMillis(start.toInstant().toEpochMilli());
        event.setEndMillis(start.plusDays(1).toInstant().toEpochMilli());
        CalendarEntry calendarEntry = CalendarEntry.fromEvent(event, event.getStartDate());

        assertThat(calendarEntry.isCurrent()).isTrue();
    }

    @Test
    public void getNextUpdateTime_forFutureEvent_returnsStartTime() {
        final ZonedDateTime startDate = now.plusMinutes(30);

        CalendarEvent event = new CalendarEvent(settings, zone, false);
        event.setStartMillis(startDate.toInstant().toEpochMilli());
        event.setEndMillis(now.plusMinutes(45).toInstant().toEpochMilli());
        CalendarEntry calendarEntry = CalendarEntry.fromEvent(event, event.getStartDate());

        assertThat(calendarEntry.getNextUpdateTime()).isEqualTo(startDate);
    }

    @Test
    public void getNextUpdateTime_forCurrentEvent_returnsEndTime() {
        final ZonedDateTime endDate = now.plusHours(2);

        CalendarEvent event = new CalendarEvent(settings, zone, false);
        event.setStartMillis(now.minusHours(2).toInstant().toEpochMilli());
        event.setEndMillis(endDate.toInstant().toEpochMilli());
        CalendarEntry calendarEntry = CalendarEntry.fromEvent(event, event.getStartDate());

        assertThat(calendarEntry.getNextUpdateTime()).isEqualTo(endDate);
    }

    @Test
    public void getNextUpdateTime_forPastEvent_returnsNull() {
        CalendarEvent event = new CalendarEvent(settings, zone, false);
        event.setStartMillis(now.minusHours(2).toInstant().toEpochMilli());
        event.setEndMillis(now.minusMinutes(1).toInstant().toEpochMilli());
        CalendarEntry calendarEntry = CalendarEntry.fromEvent(event, event.getStartDate());

        assertThat(calendarEntry.getNextUpdateTime()).isNull();
    }

    @After
    public void unsetDate() {
        DateUtil.setNow(null);
    }
}

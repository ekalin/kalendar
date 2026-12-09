package com.github.ekalin.kalendar.calendar;

import com.github.ekalin.kalendar.prefs.InstanceSettings;
import com.github.ekalin.kalendar.util.DateUtil;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public class CalendarEvent {
    private final InstanceSettings settings;
    private final ZoneId zone;
    private final boolean allDay;

    private int eventId;
    private String title;
    private ZonedDateTime startDate;
    private ZonedDateTime endDate;
    private int color;
    private String location;
    private boolean alarmActive;
    private boolean recurring;

    public CalendarEvent(InstanceSettings settings, ZoneId zone, boolean allDay) {
        this.settings = settings;
        this.zone = zone;
        this.allDay = allDay;
    }

    public ZonedDateTime getStartDate() {
        return startDate;
    }

    public void setStartMillis(long startMillis) {
        this.startDate = dateFromMillis(startMillis);
        fixEndDate();
    }

    public long getStartMillis() {
        return dateToMillis(startDate);
    }

    private ZonedDateTime dateFromMillis(long millis) {
        return allDay ? fromAllDayMillis(millis) : ZonedDateTime.ofInstant(Instant.ofEpochMilli(millis), zone);
    }

    private ZonedDateTime fromAllDayMillis(long millis) {
        ZonedDateTime utcDate = ZonedDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC);
        return ZonedDateTime.of(utcDate.getYear(), utcDate.getMonthValue(), utcDate.getDayOfMonth(),
                0, 0, 0, 0,
                zone);
    }

    private void fixEndDate() {
        if (endDate == null || !endDate.isAfter(startDate)) {
            endDate = allDay ? startDate.plusDays(1) : startDate.plusSeconds(1);
        }
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ZonedDateTime getEndDate() {
        return endDate;
    }

    public void setEndMillis(long endMillis) {
        this.endDate = dateFromMillis(endMillis);
        fixEndDate();
    }

    public long getEndMillis() {
        return dateToMillis(endDate);
    }

    private long dateToMillis(ZonedDateTime date) {
        return allDay ? toAllDayMillis(date) : date.toInstant().toEpochMilli();
    }

    private long toAllDayMillis(ZonedDateTime date) {
        ZonedDateTime utcDate = ZonedDateTime.of(date.getYear(), date.getMonthValue(), date.getDayOfMonth(), 0, 0, 0, 0,
                ZoneOffset.UTC);
        return utcDate.toInstant().toEpochMilli();
    }

    public ZoneId getZone() {
        return zone;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public boolean isAllDay() {
        return allDay;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation() {
        return location;
    }

    public void setAlarmActive(boolean active) {
        this.alarmActive = active;
    }

    public boolean isAlarmActive() {
        return alarmActive;
    }

    public void setRecurring(boolean recurring) {
        this.recurring = recurring;
    }

    public boolean isRecurring() {
        return recurring;
    }

    @Override
    public String toString() {
        return "CalendarEvent [eventId=" + eventId
                + (title != null ? ", title=" + title : "")
                + ", startDate=" + getStartDate()
                + (endDate != null ? ", endDate=" + endDate : "")
                + ", color=" + color
                + ", allDay=" + allDay
                + ", alarmActive=" + alarmActive
                + ", recurring=" + recurring
                + (location != null ? ", location=" + location : "") + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CalendarEvent that = (CalendarEvent) o;
        if (eventId != that.eventId || !startDate.equals(that.startDate)) {
            return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = eventId;
        result += 31 * startDate.hashCode();
        return result;
    }

    public boolean isActive() {
        ZonedDateTime now = DateUtil.now(zone);
        return startDate.isBefore(now) && endDate.isAfter(now);
    }

    public boolean isPartOfMultiDayEvent() {
        return endDate.with(LocalTime.MIN).isAfter(startDate.with(LocalTime.MIN));
    }

    public InstanceSettings getSettings() {
        return settings;
    }
}

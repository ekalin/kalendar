package com.github.ekalin.kalendar.widget;

import com.github.ekalin.kalendar.util.DateUtil;

import java.time.Duration;
import java.time.LocalTime;
import java.time.ZonedDateTime;

public class WidgetEntry implements Comparable<WidgetEntry> {
    private ZonedDateTime startDate;
    private int priority;

    protected WidgetEntry(int priority) {
        this.priority = priority;
    }

    public ZonedDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(ZonedDateTime startDate) {
        this.startDate = startDate;
    }

    public ZonedDateTime getStartDay() {
        return getStartDate().with(LocalTime.MIN);
    }

    public int getDaysFromToday() {
        return (int) Duration.between(DateUtil.now(startDate.getZone()).with(LocalTime.MIN),
                startDate.with(LocalTime.MIN)).toDays();
    }

    public boolean isCurrent() {
        return false;
    }

    public ZonedDateTime getNextUpdateTime() {
        return null;
    }

    @Override
    public int compareTo(WidgetEntry otherEvent) {
        int order = getStartDay().compareTo(otherEvent.getStartDay());
        if (order != 0) {
            return order;
        }

        order = Integer.signum(priority - otherEvent.priority);
        if (order != 0) {
            return order;
        }

        order = getDateForSortingWithinDay().compareTo(otherEvent.getDateForSortingWithinDay());
        return order;
    }

    protected ZonedDateTime getDateForSortingWithinDay() {
        return getStartDate();
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + " [startDate=" + startDate + "]";
    }
}

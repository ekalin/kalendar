package com.github.ekalin.kalendar.widget;

import com.github.ekalin.kalendar.task.TaskEvent;
import com.github.ekalin.kalendar.util.DateUtil;

import java.time.LocalTime;
import java.time.ZonedDateTime;

public class TaskEntry extends WidgetEntry {
    private TaskEvent event;

    private TaskEntry() {
        super(20);
    }

    public static TaskEntry fromEvent(TaskEvent event) {
        TaskEntry entry = new TaskEntry();
        entry.event = event;

        ZonedDateTime now = DateUtil.now(event.getZone());
        if (event.getStartDate().isBefore(now)) {
            entry.setStartDate(now.with(LocalTime.MIN));
        } else {
            entry.setStartDate(event.getStartDate());
        }

        return entry;
    }

    public String getTitle() {
        return event.getTitle();
    }

    public TaskEvent getEvent() {
        return event;
    }

    @Override
    public boolean isCurrent() {
        return getStartDate().with(LocalTime.MIN).equals(DateUtil.now(event.getZone()).with(LocalTime.MIN));
    }

    @Override
    protected ZonedDateTime getDateForSortingWithinDay() {
        return event.getDueDate();
    }

    @Override
    public String toString() {
        return "TaskEntry ["
                + "startDate=" + getStartDate()
                + ", event=" + event
                + "]";
    }
}

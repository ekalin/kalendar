package com.github.ekalin.kalendar.task;

import com.github.ekalin.kalendar.util.DateUtil;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class TaskEvent {
    private long id;
    private String title;
    private ZonedDateTime startDate;
    private ZonedDateTime dueDate;
    private ZoneId zone;
    private int color;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ZonedDateTime getStartDate() {
        return startDate;
    }

    public ZonedDateTime getDueDate() {
        return dueDate;
    }

    public void setDates(Long startDateMillis, Long dueDateMillis) {
        if (startDateMillis != null) {
            this.startDate = Instant.ofEpochMilli(startDateMillis).atZone(zone);

            if (dueDateMillis != null) {
                this.dueDate = Instant.ofEpochMilli(dueDateMillis).atZone(zone);
            } else {
                this.dueDate = this.startDate;
            }
        } else if (dueDateMillis != null) {
            this.startDate = Instant.ofEpochMilli(dueDateMillis).atZone(zone);
            this.dueDate = this.startDate;
        } else {
            this.startDate = DateUtil.now(zone);
            this.dueDate = this.startDate.plusYears(50);
        }
    }

    public ZoneId getZone() {
        return zone;
    }

    public void setZone(ZoneId zone) {
        this.zone = zone;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskEvent taskEvent = (TaskEvent) o;
        return id == taskEvent.id &&
                color == taskEvent.color &&
                title.equals(taskEvent.title) &&
                startDate.equals(taskEvent.startDate) &&
                dueDate.equals(taskEvent.dueDate);
    }

    @Override
    public int hashCode() {
        int result = Long.valueOf(id).hashCode();
        result += 31 * title.hashCode();
        result += 31 * startDate.hashCode();
        result += 31 * dueDate.hashCode();
        result += 31 * color;
        return result;
    }

    @Override
    public String toString() {
        return "TaskEvent{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", startDate=" + startDate +
                ", dueDate=" + dueDate +
                ", color=" + color +
                '}';
    }
}

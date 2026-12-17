package com.github.ekalin.kalendar.widget;

import com.github.ekalin.kalendar.task.TaskEvent;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

import static com.google.common.truth.Truth.assertThat;

public class TaskEntryTest {
    @Test
    public void startDateOfEntryIsTodayIfStartDateOfTaskIsInThePast() {
        TaskEvent task = new TaskEvent();
        task.setZone(ZoneId.systemDefault());
        task.setDates(Instant.now().minus(2, ChronoUnit.DAYS).toEpochMilli(), null);
        TaskEntry taskEntry = TaskEntry.fromEvent(task);

        assertThat(taskEntry.getStartDate()).isEqualTo(ZonedDateTime.now().with(LocalTime.MIN));
    }

    @Test
    public void startDateOfEntryIsStartDateOfTaskIfTaskIsNotInThePast() {
        ZonedDateTime startDate = ZonedDateTime.now().withNano(0).plusHours(3);

        TaskEvent task = new TaskEvent();
        task.setZone(ZoneId.systemDefault());
        task.setDates(startDate.toInstant().toEpochMilli(), null);
        TaskEntry taskEntry = TaskEntry.fromEvent(task);

        assertThat(taskEntry.getStartDate()).isEqualTo(startDate);
    }

    @Test
    public void isCurrent_forTodayTask_returnsTrue() {
        TaskEvent task = new TaskEvent();
        task.setZone(ZoneId.systemDefault());
        task.setDates(ZonedDateTime.now().with(LocalTime.MIN).plusHours(5).toInstant().toEpochMilli(), null);
        TaskEntry taskEntry = TaskEntry.fromEvent(task);

        assertThat(taskEntry.isCurrent()).isTrue();
    }

    @Test
    public void isCurrent_forFutureTask_returnsFalse() {
        TaskEvent task = new TaskEvent();
        task.setZone(ZoneId.systemDefault());
        task.setDates(Instant.now().plus(2, ChronoUnit.DAYS).toEpochMilli(), null);
        TaskEntry taskEntry = TaskEntry.fromEvent(task);

        assertThat(taskEntry.isCurrent()).isFalse();
    }
}

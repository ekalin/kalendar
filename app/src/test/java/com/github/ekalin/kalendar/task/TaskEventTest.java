package com.github.ekalin.kalendar.task;

import com.github.ekalin.kalendar.testutil.DateAssert;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static com.google.common.truth.Truth.assertThat;

public class TaskEventTest {
    @Test
    public void setDates_withStartAndDue_usesBothDates() {
        ZonedDateTime start = ZonedDateTime.now().withNano(0).minusHours(1);
        ZonedDateTime due = ZonedDateTime.now().withNano(0).plusHours(2);

        TaskEvent taskEvent = new TaskEvent();
        taskEvent.setZone(ZoneId.systemDefault());
        taskEvent.setDates(start.toInstant().toEpochMilli(), due.toInstant().toEpochMilli());

        assertThat(taskEvent.getStartDate()).isEqualTo(start);
        assertThat(taskEvent.getDueDate()).isEqualTo(due);
    }

    @Test
    public void setDates_withStartButNotDue_usesStartAsDueDate() {
        ZonedDateTime start = ZonedDateTime.now().withNano(0).minusHours(10);

        TaskEvent taskEvent = new TaskEvent();
        taskEvent.setZone(ZoneId.systemDefault());
        taskEvent.setDates(start.toInstant().toEpochMilli(), null);

        assertThat(taskEvent.getStartDate()).isEqualTo(start);
        assertThat(taskEvent.getDueDate()).isEqualTo(start);
    }

    @Test
    public void setDates_withDueButNotStart_usesDueAsStart() {
        ZonedDateTime due = ZonedDateTime.now().withNano(0).plusDays(3);

        TaskEvent taskEvent = new TaskEvent();
        taskEvent.setZone(ZoneId.systemDefault());
        taskEvent.setDates(null, due.toInstant().toEpochMilli());

        assertThat(taskEvent.getStartDate()).isEqualTo(due);
        assertThat(taskEvent.getDueDate()).isEqualTo(due);
    }

    @Test
    public void setDates_withoutAnyDates() {
        // Start date should be now
        // End date is set to a long time in the future so they are sorted last
        ZonedDateTime now = ZonedDateTime.now();

        TaskEvent taskEvent = new TaskEvent();
        taskEvent.setZone(ZoneId.systemDefault());
        taskEvent.setDates(null, null);

        DateAssert.assertDatesWithTolerance(taskEvent.getStartDate(), now);
        assertThat(taskEvent.getDueDate()).isAtLeast(now.plusYears(50));
    }
}

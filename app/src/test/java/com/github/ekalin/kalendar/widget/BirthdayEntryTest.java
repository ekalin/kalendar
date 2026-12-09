package com.github.ekalin.kalendar.widget;

import com.github.ekalin.kalendar.birthday.BirthdayEvent;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static com.google.common.truth.Truth.assertThat;


public class BirthdayEntryTest {
    @Test
    public void startDateIsTheEventDate() {
        BirthdayEvent event = new BirthdayEvent();
        event.setDate(LocalDate.of(2020, 9, 18));
        event.setZone(ZoneId.systemDefault());

        BirthdayEntry entry = BirthdayEntry.fromEvent(event);

        assertThat(entry.getStartDate()).isEqualTo(ZonedDateTime.of(2020, 9, 18, 0, 0, 0, 0, ZoneId.systemDefault()));
    }
}

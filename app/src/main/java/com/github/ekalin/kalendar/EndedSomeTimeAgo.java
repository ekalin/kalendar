package com.github.ekalin.kalendar;

import java.time.LocalTime;
import java.time.ZonedDateTime;

public enum EndedSomeTimeAgo {
    NONE("NONE", 0),
    TODAY("TODAY", 0) {
        @Override
        public ZonedDateTime endedAt(ZonedDateTime now) {
            return now.with(LocalTime.MIN);
        }
    },
    ONE_HOUR("ONE_HOUR", 1),
    TWO_HOURS("TWO_HOURS", 2),
    FOUR_HOURS("FOUR_HOURS", 4),
    YESTERDAY("YESTERDAY", 0) {
        @Override
        public ZonedDateTime endedAt(ZonedDateTime now) {
            return now.with(LocalTime.MIN).minusDays(1);
        }
    };

    private final String value;
    private final int hoursAgo;

    EndedSomeTimeAgo(String valueIn, int hoursAgo) {
        this.value = valueIn;
        this.hoursAgo = hoursAgo;
    }

    public ZonedDateTime endedAt(ZonedDateTime now) {
        return now.minusHours(hoursAgo);
    }

    public static EndedSomeTimeAgo fromPreferenceValue(String valueIn) {
        EndedSomeTimeAgo ended = NONE;
        for (EndedSomeTimeAgo item : EndedSomeTimeAgo.values()) {
            if (item.value.equals(valueIn)) {
                ended = item;
                break;
            }
        }
        return ended;
    }

    public String save() {
        return value;
    }
}

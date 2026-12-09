package com.github.ekalin.kalendar.testutil;

import java.time.ZonedDateTime;

import static com.google.common.truth.Truth.assertWithMessage;

public class DateAssert {
    public static void assertDatesWithTolerance(ZonedDateTime actual, ZonedDateTime expected) {
        // Since a few ms have elapsed since setNow() and setting of startOfTimeRange/endOfTimeRange, we need a
        // little fuzziness
        int toleranceMs = 500;
        assertWithMessage("%s is not equal to %s (with tolerance %sms)", actual, expected, toleranceMs)
                .that(actual.toInstant().toEpochMilli() - expected.toInstant().toEpochMilli()).isAtMost(toleranceMs);
    }
}

package com.github.ekalin.kalendar.util;

import android.content.Context;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.util.Log;
import androidx.annotation.NonNull;
import com.github.ekalin.kalendar.EndedSomeTimeAgo;
import com.github.ekalin.kalendar.R;
import com.github.ekalin.kalendar.prefs.InstanceSettings;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Formatter;
import java.util.Locale;

public class DateUtil {
    private static final String COMMA_SPACE = ", ";
    private static final int CONTACT_DATE_SIZE = 10;

    private static volatile ZonedDateTime mNow = null;
    private static volatile ZonedDateTime mNowSetAt = ZonedDateTime.now();

    public static boolean isMidnight(ZonedDateTime date) {
        return date.isEqual(date.with(LocalTime.MIN));
    }

    public static String createDayHeaderTitle(InstanceSettings settings, ZonedDateTime dateTime) {
        return createDateString(settings, dateTime, true);
    }

    public static String createDateString(InstanceSettings settings, ZonedDateTime dateTime) {
        return createDateString(settings, dateTime, false);
    }

    private static String createDateString(InstanceSettings settings, ZonedDateTime dateTime, boolean forDayHeader) {
        if (settings.getAbbreviateDates()) {
            return formatDateTime(settings, dateTime,
                    DateUtils.FORMAT_ABBREV_ALL | DateUtils.FORMAT_SHOW_DATE |
                            DateUtils.FORMAT_SHOW_WEEKDAY);
        }
        if (forDayHeader) {
            ZonedDateTime timeAtStartOfToday = ZonedDateTime.now().with(LocalTime.MIN);
            if (dateTime.with(LocalTime.MIN).isEqual(timeAtStartOfToday)) {
                return settings.getContext().getString(R.string.today);
            } else if (dateTime.with(LocalTime.MIN).isEqual(timeAtStartOfToday.plusDays(1))) {
                return createDateString(settings, dateTime, settings.getContext().getString(R.string.tomorrow));
            }
        }
        return formatDateTime(settings, dateTime,
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_WEEKDAY);
    }

    private static String createDateString(InstanceSettings settings, ZonedDateTime dateTime, String prefix) {
        return prefix + COMMA_SPACE + formatDateTime(settings, dateTime, DateUtils.FORMAT_SHOW_DATE);
    }

    public static String formatDateTime(InstanceSettings settings, ZonedDateTime dateTime, int flags) {
        return settings.isTimeZoneLocked() ?
                formatDateTimeAtTimeZone(settings, dateTime, flags, settings.getLockedTimeZoneId()) :
                DateUtils.formatDateTime(settings.getContext(), dateTime.toInstant().toEpochMilli(), flags);
    }

    private static String formatDateTimeAtTimeZone(InstanceSettings settings, ZonedDateTime dateTime,
                                                   int flags, String timeZoneId) {
        long millis = dateTime.toInstant().toEpochMilli();
        return DateUtils.formatDateRange(settings.getContext(),
                new Formatter(new StringBuilder(50), Locale.getDefault()),
                millis, millis, flags, timeZoneId).toString();
    }

    public static CharSequence getDaysFromTodayString(Context context, int daysFromToday) {
        return switch (daysFromToday) {
            case -1 -> context.getText(R.string.yesterday);
            case 0 -> context.getText(R.string.today);
            case 1 -> context.getText(R.string.tomorrow);
            default -> Integer.toString(daysFromToday);
        };
    }

    public static ZonedDateTime startOfNextDay(ZonedDateTime date) {
        return date.plusDays(1).with(LocalTime.MIN);
    }

    public static LocalDate parseContactDate(String dateStr) {
        if (dateStr.length() < CONTACT_DATE_SIZE) {
            return LocalDate.parse("2000" + dateStr.substring(1));
        }

        String onlyDateStr = dateStr.substring(0, CONTACT_DATE_SIZE);
        return LocalDate.parse(onlyDateStr);
    }

    public static LocalDate birthDateToDisplayedBirthday(LocalDate birthDate, InstanceSettings settings) {
        ZonedDateTime now = now(settings.getTimeZone());

        LocalDate adjustedDate = birthDate.withYear(now.getYear());
        if (adjustedDate.isBefore(now.toLocalDate())) {
            EndedSomeTimeAgo pastEventsRange = settings.getEventsEnded();
            if (adjustedDate.isBefore(pastEventsRange.endedAt(now).toLocalDate())) {
                adjustedDate = adjustedDate.plusYears(1);
            }
        }

        return adjustedDate;
    }

    public static void setNow(ZonedDateTime now) {
        mNowSetAt = ZonedDateTime.now();
        mNow = now;
    }

    /**
     * Usually returns real "now", but may be #setNow to some other time for testing purposes
     */
    public static ZonedDateTime now(ZoneId zone) {
        ZonedDateTime nowSetAt;
        ZonedDateTime now;
        do {
            nowSetAt = mNowSetAt;
            now = mNow;
        } while (nowSetAt != mNowSetAt); // Ensure concurrent consistency
        if (now == null) {
            return ZonedDateTime.now(zone);
        } else {
            long diffL = Instant.now().toEpochMilli() - nowSetAt.toInstant().toEpochMilli();
            int diff = 0;
            if (diffL > 0 && diffL < Integer.MAX_VALUE) {
                diff = (int) diffL;
            }
            return now.plus(diff, ChronoUnit.MILLIS);
        }
    }

    /**
     * Returns the ZoneId of the supplied timeZoneId, or the default time zone if it is invalid
     */
    @NonNull
    public static ZoneId validatedTimeZoneId(String timeZoneId) {
        if (!TextUtils.isEmpty(timeZoneId)) {
            try {
                return ZoneId.of(timeZoneId);
            } catch (DateTimeException e) {
                Log.w("validatedTimeZoneId", "The time zone is not recognized: '" + timeZoneId + "'");
            }
        }
        return ZoneId.systemDefault();
    }
}

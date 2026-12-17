package com.github.ekalin.kalendar;

import android.content.Context;
import android.database.MatrixCursor;
import android.provider.CalendarContract;
import android.provider.ContactsContract;
import androidx.test.core.app.ApplicationProvider;
import com.github.ekalin.kalendar.prefs.AllSettings;
import com.github.ekalin.kalendar.prefs.InstanceSettingsTestHelper;
import com.github.ekalin.kalendar.task.astridclone.AstridCloneTasksContract;
import com.github.ekalin.kalendar.testutil.ContentProviderForTests;
import com.github.ekalin.kalendar.util.DateUtil;
import com.github.ekalin.kalendar.widget.BirthdayEntry;
import com.github.ekalin.kalendar.widget.CalendarEntry;
import com.github.ekalin.kalendar.widget.DayHeader;
import com.github.ekalin.kalendar.widget.TaskEntry;
import com.github.ekalin.kalendar.widget.WidgetEntry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;

@RunWith(RobolectricTestRunner.class)
public class WidgetEntryFactory_IntegrationTest {
    private final Context context = ApplicationProvider.getApplicationContext();
    private final int widgetId = 1;
    private final ZoneId zone = ZoneOffset.UTC;
    private final ZonedDateTime d0 = ZonedDateTime.of(2019, 11, 10, 0, 0, 0, 0, zone);

    private ContentProviderForTests calendarProvider;
    private ContentProviderForTests taskProvider;
    private ContentProviderForTests birthdaysProvider;

    /**
     * An integration test that tries to exercise as many components as possible.
     * <p>
     * Today, or D0 is Sunday, 2019-11-10.
     * <p>
     * The following entries are created:
     * <p>
     * -- D-1
     * * Mary's birthday [Birthday]
     * * Finished event [Regular event]
     * <p>
     * -- D0
     * * Write integration test [Task, due on D-1]
     * * Review other tests [Task, starts on D-3, due on D0]
     * * Kalendar's birthday [Birthday]
     * * Kalendar launch day [All day event]
     * <p>
     * -- D2
     * * Time off [Start of all day event]
     * * Medical appointment [Regular event]
     * <p>
     * -- D3
     * * Prepare release [Task, starts on D3]
     * * John's Birthday [Birthday]
     * * Time off [End of all day event]
     * <p>
     * -- D5
     * * Rentar car [Multi-day event starting at 13h00]
     * * Dentist [Regular event]
     * <p>
     * -- D6
     * * Rental car [Continuation]
     * <p>
     * -- D7
     * * Rental car [End of multi-day event at 16h30]
     */
    @Test
    public void multipleEventsTests() {
        setupWidget();
        createEntries();

        WidgetEntryFactory factory = new WidgetEntryFactory(context, widgetId, AllSettings.instanceFromId(context, widgetId));
        List<WidgetEntry> entries = factory.getWidgetEntries();

        checkEntries(entries);

        tearDown();
    }

    private void setupWidget() {
        DateUtil.setNow(d0);

        calendarProvider = Robolectric.setupContentProvider(ContentProviderForTests.class,
                CalendarContract.Instances.CONTENT_URI.getAuthority());
        taskProvider = Robolectric.setupContentProvider(ContentProviderForTests.class,
                AstridCloneTasksContract.Tasks.PROVIDER_URI.getAuthority());
        birthdaysProvider = Robolectric.setupContentProvider(ContentProviderForTests.class,
                ContactsContract.AUTHORITY);

        InstanceSettingsTestHelper settingsHelper = new InstanceSettingsTestHelper(context, widgetId);
        settingsHelper.setLockedTimeZoneId(zone.getId());
        settingsHelper.setTaskSource("ASTRID_CLONE");
        settingsHelper.setEventsEnded(EndedSomeTimeAgo.YESTERDAY);
        settingsHelper.setShowBirthdays(true);
    }

    private void createEntries() {
        createCalendarEntries();
        createTaskEntries();
        createBirthdays();
    }

    private void createCalendarEntries() {
        MatrixCursor cursor = new MatrixCursor(new String[]{
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.EVENT_LOCATION,
                CalendarContract.Instances.HAS_ALARM,
                CalendarContract.Instances.RRULE,
                CalendarContract.Instances.DISPLAY_COLOR,
        });

        addCalendarRow(cursor, 13L, "Kalendar launch day", d0, d0.plusDays(1), true, "Android Studio");
        addCalendarRow(cursor, 15L, "Finished event", d0.minusDays(1).plusHours(16), d0.minusDays(1).plusHours(18),
                false, null);
        addCalendarRow(cursor, 28L, "Rental car", d0.plusDays(5).plusHours(13),
                d0.plusDays(7).plusHours(16).plusMinutes(30), false, null);
        addCalendarRow(cursor, 32L, "Time off", d0.plusDays(2), d0.plusDays(4), true, "");
        addCalendarRow(cursor, 33L, "Medical appointment", d0.plusDays(2).plusHours(9),
                d0.plusDays(2).plusHours(10).plusMinutes(15), false, "Hospital");
        addCalendarRow(cursor, 34L, "Dentist", d0.plusDays(5).plusHours(14).plusMinutes(30),
                d0.plusDays(5).plusHours(15), false, null);
        calendarProvider.setQueryResult(cursor);
    }

    private void addCalendarRow(MatrixCursor cursor, long id, String title,
                                ZonedDateTime startTime, ZonedDateTime endTime,
                                boolean allDay, String location) {
        cursor.newRow()
                .add(CalendarContract.Instances.EVENT_ID, id)
                .add(CalendarContract.Instances.TITLE, title)
                .add(CalendarContract.Instances.BEGIN, startTime.toInstant().toEpochMilli())
                .add(CalendarContract.Instances.END, endTime.toInstant().toEpochMilli())
                .add(CalendarContract.Instances.ALL_DAY, allDay ? 1 : 0)
                .add(CalendarContract.Instances.EVENT_LOCATION, location)
                .add(CalendarContract.Instances.HAS_ALARM, 0)
                .add(CalendarContract.Instances.RRULE, null)
                .add(CalendarContract.Instances.DISPLAY_COLOR, 0);
    }

    private void createTaskEntries() {
        MatrixCursor cursor = new MatrixCursor(new String[]{
                AstridCloneTasksContract.Tasks.COLUMN_ID,
                AstridCloneTasksContract.Tasks.COLUMN_TITLE,
                AstridCloneTasksContract.Tasks.COLUMN_START_DATE,
                AstridCloneTasksContract.Tasks.COLUMN_DUE_DATE,
                AstridCloneTasksContract.Tasks.COLUMN_COLOR_LOCAL,
        });

        addTaskRow(cursor, 2L, "Prepare release", d0.plusDays(3), null);
        addTaskRow(cursor, 4L, "Review other tests", d0.minusDays(3), d0);
        addTaskRow(cursor, 3L, "Write integration test", null, d0.minusDays(1));
        taskProvider.setQueryResult(cursor);
    }

    private void addTaskRow(MatrixCursor cursor, long id, String title, ZonedDateTime startDate, ZonedDateTime dueDate) {
        cursor.newRow()
                .add(AstridCloneTasksContract.Tasks.COLUMN_ID, id)
                .add(AstridCloneTasksContract.Tasks.COLUMN_TITLE, title)
                .add(AstridCloneTasksContract.Tasks.COLUMN_START_DATE, startDate != null ? startDate.toInstant().toEpochMilli() : null)
                .add(AstridCloneTasksContract.Tasks.COLUMN_DUE_DATE, dueDate != null ? dueDate.toInstant().toEpochMilli() : null)
                .add(AstridCloneTasksContract.Tasks.COLUMN_COLOR_LOCAL, 0);
    }

    public void createBirthdays() {
        MatrixCursor matrixCursor = new MatrixCursor(new String[]{
                ContactsContract.CommonDataKinds.Event._ID,
                ContactsContract.CommonDataKinds.Event.LOOKUP_KEY,
                ContactsContract.CommonDataKinds.Event.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Event.START_DATE,
        });

        addBirthdayRow(matrixCursor, 98L, "Kalendar", d0);
        addBirthdayRow(matrixCursor, 32L, "John", d0.plusDays(3).withYear(1975));
        addBirthdayRow(matrixCursor, 76L, "Mary", d0.minusDays(1).withYear(1980));
        birthdaysProvider.setQueryResult(matrixCursor);
    }

    private void addBirthdayRow(MatrixCursor cursor, long id, String name, ZonedDateTime date) {
        String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        cursor.newRow()
                .add(ContactsContract.CommonDataKinds.Event._ID, id)
                .add(ContactsContract.CommonDataKinds.Event.LOOKUP_KEY, String.valueOf(id))
                .add(ContactsContract.CommonDataKinds.Event.DISPLAY_NAME, name)
                .add(ContactsContract.CommonDataKinds.Event.START_DATE, dateStr);
    }

    private void checkEntries(List<WidgetEntry> entries) {
        int event = 0;
        checkDayHeader(entries.get(event++), d0.minusDays(1));
        checkBirthday(entries.get(event++), "Mary's birthday");
        checkCalendar(entries.get(event++), "Finished event", "4:00 PM - 6:00 PM", "");

        checkDayHeader(entries.get(event++), d0);
        checkTask(entries.get(event++), "Write integration test");
        checkTask(entries.get(event++), "Review other tests");
        checkBirthday(entries.get(event++), "Kalendar's birthday");
        checkCalendar(entries.get(event++), "Kalendar launch day", "", "Android Studio");

        checkDayHeader(entries.get(event++), d0.plusDays(2));
        checkCalendar(entries.get(event++), "Time off", "", "");
        checkCalendar(entries.get(event++), "Medical appointment", "9:00 AM - 10:15 AM", "Hospital");

        checkDayHeader(entries.get(event++), d0.plusDays(3));
        checkTask(entries.get(event++), "Prepare release");
        checkBirthday(entries.get(event++), "John's birthday");
        checkCalendar(entries.get(event++), "Time off", "", "");

        checkDayHeader(entries.get(event++), d0.plusDays(5));
        checkCalendar(entries.get(event++), "Rental car", "1:00 PM →", "");
        checkCalendar(entries.get(event++), "Dentist", "2:30 PM - 3:00 PM", "");

        checkDayHeader(entries.get(event++), d0.plusDays(6));
        checkCalendar(entries.get(event++), "Rental car", "→  →", "");

        checkDayHeader(entries.get(event++), d0.plusDays(7));
        checkCalendar(entries.get(event++), "Rental car", "→ 4:30 PM", "");

        assertThat(entries).hasSize(event);
    }

    private void checkDayHeader(WidgetEntry entry, ZonedDateTime day) {
        assertThat(entry).isInstanceOf(DayHeader.class);
        assertThat(entry.getStartDate()).isEqualTo(day);
    }

    private void checkCalendar(WidgetEntry entry, String title, String timeString, String locationString) {
        assertThat(entry).isInstanceOf(CalendarEntry.class);
        CalendarEntry calendarEntry = (CalendarEntry) entry;
        assertThat(calendarEntry.getTitle()).isEqualTo(title);
        assertThat(calendarEntry.getEventTimeString()).isEqualTo(timeString);
        assertThat(calendarEntry.getLocationString()).isEqualTo(locationString);
    }

    private void checkTask(WidgetEntry entry, String title) {
        assertThat(entry).isInstanceOf(TaskEntry.class);
        assertThat(((TaskEntry) entry).getTitle()).isEqualTo(title);
    }

    private void checkBirthday(WidgetEntry entry, String title) {
        assertThat(entry).isInstanceOf(BirthdayEntry.class);
        assertThat(((BirthdayEntry) entry).getTitle("%s's birthday")).isEqualTo(title);
    }

    private void tearDown() {
        DateUtil.setNow(null);
    }
}

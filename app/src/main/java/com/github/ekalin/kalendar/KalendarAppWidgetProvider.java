package com.github.ekalin.kalendar;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.util.Log;
import com.github.ekalin.kalendar.prefs.AllSettings;
import com.github.ekalin.kalendar.prefs.InstanceSettings;
import com.github.ekalin.kalendar.util.DateUtil;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

public class KalendarAppWidgetProvider extends AppWidgetProvider {
    private static final String TAG = KalendarAppWidgetProvider.class.getSimpleName();

    private static final int MINIMUM_UPDATE_MINUTES = 60;
    private static final int MIN_MILLIS_BETWEEN_RELOADS = 500;

    private static final Map<Integer, KalendarRemoteViewsFactory> factories = new HashMap<>();
    private static final Map<Integer, Long> lastUpdated = new HashMap<>();

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int widgetId : appWidgetIds) {
            updateWidget(context, widgetId);
        }
        KalendarUpdater.registerReceivers(context, false);
    }

    private void updateWidget(Context context, int widgetId) {
        //noinspection DataFlowIssue
        long lastUpdatedMillis = lastUpdated.getOrDefault(widgetId, 0L);
        long millisSinceLastUpdate = Math.abs(System.currentTimeMillis() - lastUpdatedMillis);
        if (millisSinceLastUpdate < MIN_MILLIS_BETWEEN_RELOADS) {
            Log.d(TAG, "onUpdate skipped, last update was " + millisSinceLastUpdate + "ms ago");
            return;
        }

        ZonedDateTime nextUpdate = getFactory(context, widgetId).updateWidget();
        lastUpdated.put(widgetId, System.currentTimeMillis());
        scheduleNextUpdate(context, widgetId, nextUpdate);
    }

    private KalendarRemoteViewsFactory getFactory(Context context, int widgetId) {
        return factories.computeIfAbsent(widgetId, (id) -> new KalendarRemoteViewsFactory(context, id));
    }

    private void scheduleNextUpdate(Context context, int widgetId, ZonedDateTime nextUpdate) {
        InstanceSettings settings = AllSettings.instanceFromId(context, widgetId);

        ZonedDateTime now = DateUtil.now(settings.getTimeZone());

        ZonedDateTime minimumUpdateInterval = now.plusMinutes(MINIMUM_UPDATE_MINUTES);
        if (minimumUpdateInterval.isBefore(nextUpdate)) {
            nextUpdate = minimumUpdateInterval;
        }

        KalendarUpdater.scheduleNextUpdate(settings, nextUpdate);
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        super.onDeleted(context, appWidgetIds);
        for (int widgetId : appWidgetIds) {
            AllSettings.delete(context, widgetId);
        }
    }

    public static int[] getWidgetIds(Context context) {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        return appWidgetManager == null
                ? new int[]{}
                : appWidgetManager.getAppWidgetIds(new ComponentName(context, KalendarAppWidgetProvider.class));
    }
}

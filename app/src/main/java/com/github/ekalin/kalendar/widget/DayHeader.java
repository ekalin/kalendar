package com.github.ekalin.kalendar.widget;

import com.github.ekalin.kalendar.util.DateUtil;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class DayHeader extends WidgetEntry {
    private final ZoneId zone;

    public DayHeader(ZonedDateTime date, ZoneId zone) {
        super(10);
        setStartDate(date.with(LocalTime.MIN));
        this.zone = zone;
    }

    @Override
    public boolean isCurrent() {
        return getStartDate().equals(DateUtil.now(zone).with(LocalTime.MIN));
    }
}

package com.duskrainfall.deepseekadapter.utils;

import com.duskrainfall.deepseekadapter.chatcompletions.message.LatestReminderMessage;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Map;

/**
 * 构造客户端latest_reminder_message
 * <date> YYYY-MM-DD
 * <weekday> 用 language 对应的语言书写
 * <location> 可选
 * <platform> App 或 Web
 * <language> 用该语言自身书写的语言名
 */
public class ReminderBuilder {

    public enum Platform {App, Web}

    public enum Language {
        Chinese("中文"), English("English");

        private final String name;
        Language(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }
    }

    // 星期映射：中文
    private static final Map<DayOfWeek, String> WEEKDAY_ZH = Map.of(
            DayOfWeek.MONDAY, "星期一",
            DayOfWeek.TUESDAY, "星期二",
            DayOfWeek.WEDNESDAY, "星期三",
            DayOfWeek.THURSDAY, "星期四",
            DayOfWeek.FRIDAY, "星期五",
            DayOfWeek.SATURDAY, "星期六",
            DayOfWeek.SUNDAY, "星期日"
    );
    // 星期映射：英文
    private static final Map<DayOfWeek, String> WEEKDAY_EN = Map.of(
            DayOfWeek.MONDAY, "Monday",
            DayOfWeek.TUESDAY, "Tuesday",
            DayOfWeek.WEDNESDAY, "Wednesday",
            DayOfWeek.THURSDAY, "Thursday",
            DayOfWeek.FRIDAY, "Friday",
            DayOfWeek.SATURDAY, "Saturday",
            DayOfWeek.SUNDAY, "Sunday"
    );

    private String date;
    private String weekday;
    private String location;
    private String platform;
    private String language;

    public ReminderBuilder(Platform platform, Language language) {
        this.platform = platform.name();
        this.language = language.getName();

        LocalDate now = LocalDate.now();
        this.date = now.toString();
        DayOfWeek weekDay = now.getDayOfWeek();
        switch (language) {
            case Chinese -> this.weekday = WEEKDAY_ZH.get(weekDay);
            case English -> this.weekday = WEEKDAY_EN.get(weekDay);
        }
        location = "";
    }

    public LatestReminderMessage create() {
        if (date == null) throw new IllegalArgumentException("Date cannot be null");
        if (weekday == null) throw new IllegalArgumentException("Weekday cannot be null");
        if (platform == null) throw new IllegalArgumentException("Platform cannot be null");
        if (language == null) throw new IllegalArgumentException("Language cannot be null");
        if (location == null) location = "";

        LatestReminderMessage message = new LatestReminderMessage();
        String content = date
                + "," + weekday
                + "," + location
                + "," + platform
                + "," + language;
        message.setContent(content);
        return message;
    }

    public String getDate() {
        return date;
    }
    public ReminderBuilder setDate(String date) {
        this.date = date;
        return this;
    }

    public String getWeekday() {
        return weekday;
    }
    public ReminderBuilder setWeekday(String weekday) {
        this.weekday = weekday;
        return this;
    }

    public String getLocation() {
        return location;
    }
    public ReminderBuilder setLocation(String location) {
        this.location = location;
        return this;
    }

    public String getPlatform() {
        return platform;
    }
    public ReminderBuilder setPlatform(String platform) {
        this.platform = platform;
        return this;
    }

    public String getLanguage() {
        return language;
    }
    public ReminderBuilder setLanguage(String language) {
        this.language = language;
        return this;
    }
}

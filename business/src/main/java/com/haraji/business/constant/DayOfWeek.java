
package com.haraji.business.constant;

import com.haraji.common.constant.Language;

public enum DayOfWeek {

    SATURDAY("Saturday", "شنبه"),
    SUNDAY("Sunday", "یکشنبه"),
    MONDAY("Monday", "دوشنبه"),
    TUESDAY("Tuesday", "سه‌شنبه"),
    WEDNESDAY("Wednesday", "چهارشنبه"),
    THURSDAY("Thursday", "پنجشنبه"),
    FRIDAY("Friday", "جمعه");

    private final String englishValue;
    private final String persianValue;

    DayOfWeek(String englishValue, String persianValue) {
        this.englishValue = englishValue;
        this.persianValue = persianValue;
    }

    public String getValue(Language language) {
        return switch (language) {
            case ENGLISH -> englishValue;
            case PERSIAN -> persianValue;
        };
    }
}

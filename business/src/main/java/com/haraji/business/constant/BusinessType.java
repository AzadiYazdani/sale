
package com.haraji.business.constant;

import com.haraji.common.constant.Language;

public enum BusinessType {

    SINGLE("Single Location", "تک‌مکانه"),
    ONLINE("Online", "اینترنتی"),
    MULTI("Multiple Branches", "چندشعبه‌ای");

    private final String englishValue;
    private final String persianValue;

    BusinessType(String englishValue, String persianValue) {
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

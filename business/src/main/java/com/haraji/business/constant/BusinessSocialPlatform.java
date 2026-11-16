package com.haraji.business.constant;

import com.haraji.common.constant.Language;

public enum BusinessSocialPlatform {

    WEBSITE("Website", "وب‌سایت"),
    INSTAGRAM("Instagram", "اینستاگرام"),
    TELEGRAM("Telegram", "تلگرام"),
    WHATSAPP("WhatsApp", "واتساپ"),
    LINKEDIN("LinkedIn", "لینکدین"),
    APARAT("Aparat", "آپارات"),
    YOUTUBE("YouTube", "یوتیوب"),
    X("X", "ایکس"),
    OTHER("Other", "سایر");

    private final String englishValue;
    private final String persianValue;

    BusinessSocialPlatform(String englishValue, String persianValue) {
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

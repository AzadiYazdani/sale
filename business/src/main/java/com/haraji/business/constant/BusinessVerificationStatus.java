
package com.haraji.business.constant;

import com.haraji.common.constant.Language;

public enum BusinessVerificationStatus {

    UNVERIFIED("Unverified", "تأییدنشده"),
    PENDING_REVIEW("Pending Review", "در انتظار بررسی"),
    VERIFIED("Verified", "تأییدشده"),
    REJECTED("Rejected", "ردشده"),
    SUSPENDED("Suspended", "تعلیق‌شده");

    private final String englishValue;
    private final String persianValue;

    BusinessVerificationStatus(String englishValue, String persianValue) {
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

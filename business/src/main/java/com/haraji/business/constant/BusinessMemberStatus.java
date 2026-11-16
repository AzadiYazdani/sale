
package com.haraji.business.constant;

import com.haraji.common.constant.Language;

public enum BusinessMemberStatus {

    PENDING("Pending", "در انتظار تأیید"),
    ACTIVE("Active", "فعال"),
    REJECTED("Rejected", "ردشده"),
    REVOKED("Revoked", "لغوشده");

    private final String englishValue;
    private final String persianValue;

    BusinessMemberStatus(String englishValue, String persianValue) {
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

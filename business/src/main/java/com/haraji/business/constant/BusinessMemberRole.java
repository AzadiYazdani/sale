
package com.haraji.business.constant;

import com.haraji.common.constant.Language;

public enum BusinessMemberRole {

    OWNER("Owner", "مالک"),
    MANAGER("Manager", "مدیر"),
    STAFF("Staff", "کارمند");

    private final String englishValue;
    private final String persianValue;

    BusinessMemberRole(String englishValue, String persianValue) {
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

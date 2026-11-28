package com.haraji.business.api.business;

import com.haraji.business.constant.BusinessType;
import com.haraji.business.constant.BusinessVerificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "اطلاعات خلاصه کسب‌وکار")
public record BusinessSummaryResponse(

        @Schema(description = "شناسه کسب‌وکار", example = "10")
        Long id,

        @Schema(description = "نام کسب‌وکار", example = "فروشگاه نمونه")
        String name,

        @Schema(description = "نوع کسب‌وکار", example = "SINGLE")
        BusinessType businessType,

        @Schema(description = "شناسه نوع فعالیت", example = "3")
        Long activityTypeId,

        @Schema(description = "عنوان نوع فعالیت", example = "فروشگاه مواد غذایی")
        String activityTypeTitle,

        @Schema(description = "شناسه شهر", example = "122")
        Long cityId,

        @Schema(description = "نام شهر", example = "تهران")
        String cityName,

        @Schema(description = "وضعیت اعتبارسنجی", example = "UNVERIFIED")
        BusinessVerificationStatus verificationStatus,

        @Schema(description = "تاریخ ثبت")
        LocalDateTime createdDate

) {
}

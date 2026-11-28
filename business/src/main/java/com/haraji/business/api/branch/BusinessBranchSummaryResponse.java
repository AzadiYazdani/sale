package com.haraji.business.api.branch;

import com.haraji.business.constant.BusinessVerificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "اطلاعات خلاصه شعبه کسب‌وکار")
public record BusinessBranchSummaryResponse(

        @Schema(description = "شناسه شعبه", example = "5")
        Long id,

        @Schema(description = "شناسه کسب‌وکار", example = "25")
        Long businessId,

        @Schema(description = "نام کسب‌وکار", example = "فروشگاه مرکزی")
        String businessName,

        @Schema(description = "نام شعبه", example = "شعبه مرکزی")
        String name,

        @Schema(description = "شناسه شهر", example = "122")
        Long cityId,

        @Schema(description = "نام شهر", example = "تهران")
        String cityName,

        @Schema(description = "تلفن ثابت", example = "02112345678")
        String telephone,

        @Schema(description = "شماره موبایل", example = "09121234567")
        String mobile,

        @Schema(description = "فعال بودن شعبه", example = "true")
        boolean active,

        @Schema(description = "وضعیت اعتبارسنجی", example = "UNVERIFIED")
        BusinessVerificationStatus verificationStatus

) {
}

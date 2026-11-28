package com.haraji.business.api.branch;

import com.haraji.business.constant.BusinessVerificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "اطلاعات شعبه کسب‌وکار")
public record BusinessBranchResponse(

        @Schema(description = "شناسه شعبه", example = "15")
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

        @Schema(description = "شناسه استان", example = "8")
        Long provinceId,

        @Schema(description = "نام استان", example = "تهران")
        String provinceName,

        @Schema(description = "نشانی شعبه")
        String address,

        @Schema(description = "کد پستی", example = "1234567890")
        String postalCode,

        @Schema(description = "تلفن ثابت", example = "02188776655")
        String telephone,

        @Schema(description = "تلفن همراه", example = "09121234567")
        String mobile,

        @Schema(description = "نام مدیر شعبه", example = "علی رضایی")
        String managerName,

        @Schema(description = "عرض جغرافیایی", example = "35.7219000")
        BigDecimal latitude,

        @Schema(description = "طول جغرافیایی", example = "51.3347000")
        BigDecimal longitude,

        @Schema(description = "فعال بودن شعبه", example = "true")
        boolean active,

        @Schema(description = "وضعیت اعتبارسنجی شعبه", example = "UNVERIFIED")
        BusinessVerificationStatus verificationStatus

) {
}

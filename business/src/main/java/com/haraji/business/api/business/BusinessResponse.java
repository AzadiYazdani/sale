package com.haraji.business.api.business;

import com.haraji.business.api.branch.BusinessBranchResponse;
import com.haraji.business.api.social.BusinessSocialLinkResponse;
import com.haraji.business.constant.BusinessType;
import com.haraji.business.constant.BusinessVerificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "اطلاعات کامل کسب‌وکار")
public record BusinessResponse(

        @Schema(description = "شناسه کسب‌وکار", example = "10")
        Long id,

        @Schema(description = "نام کسب‌وکار", example = "فروشگاه نمونه")
        String name,

        @Schema(description = "توضیحات کسب‌وکار")
        String description,

        @Schema(description = "نوع کسب‌وکار", example = "SINGLE")
        BusinessType businessType,

        @Schema(description = "شناسه نوع فعالیت", example = "3")
        Long activityTypeId,

        @Schema(description = "عنوان نوع فعالیت", example = "فروشگاه مواد غذایی")
        String activityTypeTitle,

        @Schema(description = "شناسه شهر قدیمی کسب‌وکار")
        Long cityId,

        @Schema(description = "نام شهر قدیمی کسب‌وکار")
        String cityName,

        @Schema(description = "شناسه استان قدیمی کسب‌وکار")
        Long provinceId,

        @Schema(description = "نام استان قدیمی کسب‌وکار")
        String provinceName,

        @Schema(description = "نشانی قدیمی کسب‌وکار")
        String address,

        @Schema(description = "کدپستی قدیمی کسب‌وکار")
        String postalCode,

        @Schema(description = "تلفن ثابت قدیمی کسب‌وکار")
        String telephone,

        @Schema(description = "شماره موبایل قدیمی کسب‌وکار")
        String mobile,

        @Schema(description = "عرض جغرافیایی قدیمی کسب‌وکار")
        BigDecimal latitude,

        @Schema(description = "طول جغرافیایی قدیمی کسب‌وکار")
        BigDecimal longitude,

        @Schema(description = "وضعیت اعتبارسنجی کسب‌وکار", example = "UNVERIFIED")
        BusinessVerificationStatus verificationStatus,

        @Schema(description = "تاریخ ثبت کسب‌وکار")
        LocalDateTime createdDate,

        @Schema(description = "تاریخ آخرین ویرایش")
        LocalDateTime updatedDate,

        @Schema(description = "شناسه مدیر بررسی‌کننده")
        Long reviewedByUserId,

        @Schema(description = "زمان آخرین بررسی")
        LocalDateTime reviewedAt,

        @Schema(description = "علت رد کسب‌وکار")
        String rejectionReason,

        @Schema(description = "فهرست شعب کسب‌وکار")
        List<BusinessBranchResponse> branches,

        @Schema(description = "فهرست وب‌سایت‌ها و شبکه‌های اجتماعی")
        List<BusinessSocialLinkResponse> socialLinks

) {
}

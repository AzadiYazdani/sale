package com.haraji.business.api.member;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "اطلاعات کامل عضویت کاربر در کسب‌وکار")
public record BusinessMemberResponse(

        @Schema(description = "شناسه عضویت", example = "15")
        Long id,

        @Schema(description = "شناسه کسب‌وکار", example = "10")
        Long businessId,

        @Schema(description = "نام کسب‌وکار", example = "فروشگاه نمونه")
        String businessName,

        @Schema(description = "شناسه کاربر عضو", example = "25")
        Long userId,

        @Schema(description = "نقش عضو در کسب‌وکار", example = "STAFF")
        BusinessMemberRole role,

        @Schema(description = "وضعیت عضویت", example = "ACTIVE")
        BusinessMemberStatus status,

        @Schema(description = "شناسه کاربری که درخواست را بررسی کرده است", example = "5")
        Long reviewedByUserId,

        @Schema(description = "تاریخ بررسی درخواست", example = "2026-11-17T10:30:00")
        LocalDateTime reviewedDate,

        @Schema(description = "دلیل رد درخواست", example = "اطلاعات ارائه‌شده کافی نیست")
        String rejectionReason,

        @Schema(description = "تاریخ ایجاد رکورد عضویت", example = "2026-11-17T09:00:00")
        LocalDateTime createdDate,

        @Schema(description = "تاریخ آخرین ویرایش رکورد", example = "2026-11-17T10:30:00")
        LocalDateTime updatedDate

) {
}

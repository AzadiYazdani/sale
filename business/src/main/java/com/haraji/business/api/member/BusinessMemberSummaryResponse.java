package com.haraji.business.api.member;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "اطلاعات خلاصه عضویت کاربر در کسب‌وکار")
public record BusinessMemberSummaryResponse(

        @Schema(description = "شناسه عضویت", example = "15")
        Long id,

        @Schema(description = "شناسه کاربر عضو", example = "25")
        Long userId,

        @Schema(description = "نقش عضو", example = "STAFF")
        BusinessMemberRole role,

        @Schema(description = "وضعیت عضویت", example = "ACTIVE")
        BusinessMemberStatus status,

        @Schema(description = "تاریخ ثبت درخواست عضویت", example = "2026-11-17T09:00:00")
        LocalDateTime createdDate

) {
}

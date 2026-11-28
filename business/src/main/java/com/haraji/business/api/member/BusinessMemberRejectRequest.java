package com.haraji.business.api.member;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "اطلاعات لازم برای رد درخواست عضویت")
public record BusinessMemberRejectRequest(

        @NotBlank(message = "دلیل رد درخواست الزامی است")
        @Size(max = 1000, message = "دلیل رد درخواست نمی‌تواند بیشتر از ۱۰۰۰ کاراکتر باشد")
        @Schema(
                description = "دلیل رد درخواست عضویت",
                example = "اطلاعات ارائه‌شده برای عضویت کافی نیست",
                maxLength = 1000,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String rejectionReason

) {
}

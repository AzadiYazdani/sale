package com.haraji.business.api.member;

import com.haraji.business.constant.BusinessMemberRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "درخواست تغییر نقش عضو کسب‌وکار")
public record BusinessMemberRoleUpdateRequest(

        @NotNull(message = "انتخاب نقش الزامی است")
        @Schema(
                description = "نقش جدید عضو؛ نقش OWNER از طریق این درخواست قابل تخصیص نیست",
                example = "MANAGER",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        BusinessMemberRole role

) {
}

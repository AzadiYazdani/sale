package com.haraji.business.api.business;

import com.haraji.business.api.branch.BusinessBranchCreateRequest;
import com.haraji.business.api.social.BusinessSocialLinkCreateRequest;
import com.haraji.business.constant.BusinessType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "اطلاعات موردنیاز برای ثبت کسب‌وکار")
public record BusinessCreateRequest(

        @Schema(description = "نام کسب‌وکار", example = "فروشگاه نمونه", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 200)
        String name,

        @Schema(description = "توضیحات کسب‌وکار", example = "عرضه‌کننده محصولات غذایی")

        String description,

        @Schema(description = "نوع کسب‌وکار", example = "SINGLE", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        BusinessType businessType,

        @Schema(description = "شناسه نوع فعالیت", example = "12", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Positive
        Long activityTypeId,

        @Schema(description = "فهرست شعب کسب‌وکار")
        @Valid
        List<BusinessBranchCreateRequest> branches,

        @Schema(description = "فهرست لینک‌های وب‌سایت و شبکه‌های اجتماعی")
        @Valid
        List<BusinessSocialLinkCreateRequest> socialLinks

) {
}

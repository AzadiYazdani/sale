
package com.haraji.business.api.business;

import com.haraji.business.constant.BusinessType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "اطلاعات لازم برای ویرایش کسب‌وکار")
public record BusinessUpdateRequest(

        @NotBlank(message = "نام کسب‌وکار الزامی است")
        @Size(max = 200, message = "نام کسب‌وکار نمی‌تواند بیشتر از ۲۰۰ کاراکتر باشد")
        @Schema(description = "نام کسب‌وکار", example = "فروشگاه نمونه", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @Schema(description = "توضیحات کسب‌وکار", example = "عرضه‌کننده محصولات غذایی")
        String description,

        @NotNull(message = "انتخاب نوع کسب‌وکار الزامی است")
        @Schema(description = "نوع کسب‌وکار", example = "SINGLE", requiredMode = Schema.RequiredMode.REQUIRED)
        BusinessType businessType,

        @NotNull(message = "انتخاب نوع فعالیت الزامی است")
        @Positive(message = "شناسه نوع فعالیت باید مثبت باشد")
        @Schema(description = "شناسه نوع فعالیت", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
        Long activityTypeId

) {
}

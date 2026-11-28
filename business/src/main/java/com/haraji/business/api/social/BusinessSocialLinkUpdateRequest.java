package com.haraji.business.dto.social.request;

import com.haraji.business.constant.BusinessSocialPlatform;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "اطلاعات لازم برای ویرایش لینک شبکه اجتماعی کسب‌وکار")
public record BusinessSocialLinkUpdateRequest(

        @NotNull(message = "انتخاب پلتفرم الزامی است")
        @Schema(
                description = "نوع پلتفرم",
                example = "INSTAGRAM",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        BusinessSocialPlatform platform,

        @NotBlank(message = "آدرس لینک الزامی است")
        @Size(max = 1000, message = "آدرس لینک نمی‌تواند بیشتر از ۱۰۰۰ کاراکتر باشد")
        @Schema(
                description = "آدرس کامل لینک با پروتکل http یا https",
                example = "https://www.instagram.com/example",
                maxLength = 1000,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String url,

        @Size(max = 150, message = "عنوان نمی‌تواند بیشتر از ۱۵۰ کاراکتر باشد")
        @Schema(
                description = "عنوان نمایشی لینک",
                example = "صفحه اینستاگرام فروشگاه",
                maxLength = 150
        )
        String title,

        @Min(value = 0, message = "ترتیب نمایش نمی‌تواند منفی باشد")
        @Schema(
                description = "ترتیب نمایش لینک",
                example = "0",
                minimum = "0"
        )
        Integer displayOrder

) {
}

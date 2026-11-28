package com.haraji.business.api.social;

import com.haraji.business.constant.BusinessSocialPlatform;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "لینک وب‌سایت یا شبکه اجتماعی کسب‌وکار")
public record BusinessSocialLinkResponse(

        @Schema(description = "شناسه لینک", example = "5")
        Long id,

        @Schema(description = "شناسه کسب‌وکار", example = "25")
        Long businessId,

        @Schema(description = "نام کسب‌وکار", example = "فروشگاه مرکزی")
        String businessName,

        @Schema(description = "نوع پلتفرم", example = "INSTAGRAM")
        BusinessSocialPlatform platform,

        @Schema(description = "نشانی لینک", example = "https://instagram.com/example")
        String url,

        @Schema(description = "عنوان لینک", example = "صفحه اینستاگرام")
        String title,

        @Schema(description = "ترتیب نمایش", example = "1")
        Integer displayOrder,

        @Schema(description = "فعال بودن لینک", example = "true")
        boolean active

) {
}

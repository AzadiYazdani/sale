package com.haraji.business.dto.social.response;

import com.haraji.business.constant.BusinessSocialPlatform;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "اطلاعات خلاصه لینک شبکه اجتماعی")
public record BusinessSocialLinkSummaryResponse(

        @Schema(description = "شناسه لینک", example = "12")
        Long id,

        @Schema(description = "نوع پلتفرم", example = "INSTAGRAM")
        BusinessSocialPlatform platform,

        @Schema(description = "آدرس لینک", example = "https://www.instagram.com/example")
        String url,

        @Schema(description = "عنوان نمایشی لینک", example = "صفحه اینستاگرام فروشگاه")
        String title,

        @Schema(description = "ترتیب نمایش", example = "0")
        Integer displayOrder,

        @Schema(description = "فعال بودن لینک", example = "true")
        boolean active

) {
}

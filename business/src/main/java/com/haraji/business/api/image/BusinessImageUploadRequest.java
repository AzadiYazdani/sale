
package com.haraji.business.api.image;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

@Schema(
        name = "BusinessImageUploadRequest",
        description = "اطلاعات تکمیلی تصویر کسب‌وکار یا شعبه"
)
public record BusinessImageUploadRequest(

        @Schema(
                description = "متن جایگزین تصویر برای دسترس‌پذیری و موتورهای جست‌وجو",
                example = "تصویر نمای بیرونی فروشگاه",
                maxLength = 300,
                nullable = true
        )
        @Size(max = 300, message = "متن جایگزین حداکثر ۳۰۰ کاراکتر است")
        String altText,

        @Schema(
                description = "ترتیب نمایش تصویر؛ عدد کوچک‌تر زودتر نمایش داده می‌شود",
                example = "0",
                minimum = "0",
                defaultValue = "0"
        )
        @Min(value = 0, message = "ترتیب نمایش نمی‌تواند منفی باشد")
        Integer displayOrder

) {
}

package com.haraji.business.api.branch;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "اطلاعات موردنیاز برای ثبت شعبه کسب‌وکار")
public record BusinessBranchCreateRequest(

        @Schema(description = "نام شعبه", example = "شعبه مرکزی", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 150)
        String name,

        @Schema(description = "شناسه شهر محل شعبه", example = "122", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Positive
        Long cityId,

        @Schema(description = "نشانی کامل شعبه", example = "تهران، خیابان ولیعصر، پلاک ۱۰")
        @NotBlank
        @Size(max = 1000)
        String address,

        @Schema(description = "کد پستی شعبه", example = "1234567890")
        @Size(max = 10)
        String postalCode,

        @Schema(description = "تلفن ثابت شعبه", example = "02188776655")
        @Size(max = 30)
        String telephone,

        @Schema(description = "شماره تلفن همراه شعبه", example = "09121234567")
        @Size(max = 30)
        String mobile,

        @Schema(description = "نام مدیر شعبه", example = "علی رضایی")
        @Size(max = 150)
        String managerName,

        @Schema(description = "عرض جغرافیایی", example = "35.7219000")
        BigDecimal latitude,

        @Schema(description = "طول جغرافیایی", example = "51.3347000")
        BigDecimal longitude

) {
}

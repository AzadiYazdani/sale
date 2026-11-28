package com.haraji.business.api.branch;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "اطلاعات لازم برای ویرایش شعبه کسب‌وکار")
public record BusinessBranchUpdateRequest(

        @NotBlank(message = "نام شعبه الزامی است")
        @Size(max = 150, message = "نام شعبه نمی‌تواند بیشتر از ۱۵۰ کاراکتر باشد")
        @Schema(description = "نام شعبه", example = "شعبه مرکزی", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @NotNull(message = "انتخاب شهر الزامی است")
        @Positive(message = "شناسه شهر باید مثبت باشد")
        @Schema(description = "شناسه شهر شعبه", example = "122", requiredMode = Schema.RequiredMode.REQUIRED)
        Long cityId,

        @NotBlank(message = "نشانی شعبه الزامی است")
        @Size(max = 1000, message = "نشانی نمی‌تواند بیشتر از ۱۰۰۰ کاراکتر باشد")
        @Schema(description = "نشانی شعبه", example = "تهران، خیابان ولیعصر", requiredMode = Schema.RequiredMode.REQUIRED)
        String address,

        @Size(max = 10, message = "کدپستی نمی‌تواند بیشتر از ۱۰ کاراکتر باشد")
        @Schema(description = "کدپستی شعبه", example = "1234567890")
        String postalCode,

        @Size(max = 30, message = "تلفن نمی‌تواند بیشتر از ۳۰ کاراکتر باشد")
        @Schema(description = "تلفن ثابت شعبه", example = "02112345678")
        String telephone,

        @Size(max = 30, message = "شماره موبایل نمی‌تواند بیشتر از ۳۰ کاراکتر باشد")
        @Schema(description = "شماره موبایل شعبه", example = "09121234567")
        String mobile,

        @Size(max = 150, message = "نام مدیر نمی‌تواند بیشتر از ۱۵۰ کاراکتر باشد")
        @Schema(description = "نام مدیر شعبه", example = "علی رضایی")
        String managerName,

        @DecimalMin(value = "-90.0", message = "عرض جغرافیایی نامعتبر است")
        @DecimalMax(value = "90.0", message = "عرض جغرافیایی نامعتبر است")
        @Digits(integer = 3, fraction = 7, message = "دقت عرض جغرافیایی نامعتبر است")
        @Schema(description = "عرض جغرافیایی شعبه", example = "35.6892000")
        BigDecimal latitude,

        @DecimalMin(value = "-180.0", message = "طول جغرافیایی نامعتبر است")
        @DecimalMax(value = "180.0", message = "طول جغرافیایی نامعتبر است")
        @Digits(integer = 3, fraction = 7, message = "دقت طول جغرافیایی نامعتبر است")
        @Schema(description = "طول جغرافیایی شعبه", example = "51.3890000")
        BigDecimal longitude

) {
}

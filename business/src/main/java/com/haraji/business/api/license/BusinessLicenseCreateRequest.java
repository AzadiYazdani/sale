
package com.haraji.business.dto.license.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(
        name = "BusinessLicenseCreateRequest",
        description = "اطلاعات موردنیاز برای ثبت پروانه کسب"
)
public record BusinessLicenseCreateRequest(

        @Schema(
                description = "شماره پروانه کسب",
                example = "123456789",
                maxLength = 100,
                nullable = true
        )
        @Size(max = 100, message = "شماره پروانه حداکثر ۱۰۰ کاراکتر است")
        String licenseNumber,

        @Schema(
                description = "شناسه اتحادیه صنفی",
                example = "12",
                nullable = true
        )
        @Positive(message = "شناسه اتحادیه معتبر نیست")
        Long businessUnionId,

        @Schema(
                description = "شناسه گروه شغلی",
                example = "5",
                nullable = true
        )
        @Positive(message = "شناسه گروه شغلی معتبر نیست")
        Long businessCategoryId,

        @Schema(
                description = "تاریخ صدور پروانه",
                example = "2025-03-21",
                type = "string",
                format = "date",
                nullable = true
        )
        LocalDate issueDate,

        @Schema(
                description = "تاریخ انقضای پروانه",
                example = "2027-03-21",
                type = "string",
                format = "date",
                nullable = true
        )
        LocalDate expiryDate

) {
}

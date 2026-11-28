package com.haraji.business.api.license;

import com.haraji.business.constant.BusinessVerificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(
        name = "BusinessLicenseResponse",
        description = "اطلاعات پروانه کسب"
)
public record BusinessLicenseResponse(

        @Schema(
                description = "شناسه پروانه",
                example = "25"
        )
        Long id,

        @Schema(
                description = "شناسه کسب‌وکار؛ در صورت تعلق پروانه به کسب‌وکار مقدار دارد",
                example = "10",
                nullable = true
        )
        Long businessId,

        @Schema(
                description = "نام کسب‌وکار",
                example = "فروشگاه نمونه",
                nullable = true
        )
        String businessName,

        @Schema(
                description = "شناسه شعبه؛ در صورت تعلق پروانه به شعبه مقدار دارد",
                example = "15",
                nullable = true
        )
        Long branchId,

        @Schema(
                description = "نام شعبه",
                example = "شعبه مرکزی",
                nullable = true
        )
        String branchName,

        @Schema(
                description = "شماره پروانه کسب",
                example = "123456789",
                nullable = true
        )
        String licenseNumber,

        @Schema(
                description = "شناسه اتحادیه صنفی",
                example = "12",
                nullable = true
        )
        Long businessUnionId,

        @Schema(
                description = "عنوان اتحادیه صنفی",
                example = "اتحادیه فروشندگان لوازم خانگی",
                nullable = true
        )
        String businessUnionTitle,

        @Schema(
                description = "شناسه گروه شغلی",
                example = "5",
                nullable = true
        )
        Long businessCategoryId,

        @Schema(
                description = "عنوان گروه شغلی",
                example = "فروش لوازم خانگی",
                nullable = true
        )
        String businessCategoryTitle,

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
        LocalDate expiryDate,

        @Schema(
                description = "مسیر یا شناسه دسترسی به فایل پروانه",
                example = "/files/business/licenses/license-25.pdf",
                nullable = true
        )
        String documentPath,

        @Schema(
                description = "وضعیت تأیید پروانه",
                example = "UNVERIFIED"
        )
        BusinessVerificationStatus verificationStatus,

        @Schema(
                description = "آیا این پروانه، پروانه جاری مالک است؟",
                example = "true"
        )
        boolean current,

        @Schema(
                description = "شناسه کاربری بررسی‌کننده پروانه",
                example = "2",
                nullable = true
        )
        Long reviewedByUserId,

        @Schema(
                description = "تاریخ بررسی پروانه",
                example = "2025-04-01T10:30:00",
                type = "string",
                format = "date-time",
                nullable = true
        )
        LocalDateTime reviewedDate,

        @Schema(
                description = "علت رد پروانه",
                example = "تصویر پروانه خوانا نیست",
                nullable = true
        )
        String rejectionReason,

        @Schema(
                description = "تاریخ ثبت پروانه",
                example = "2025-03-21T12:30:00",
                type = "string",
                format = "date-time"
        )
        LocalDateTime createdDate,

        @Schema(
                description = "تاریخ آخرین ویرایش پروانه",
                example = "2025-04-01T10:30:00",
                type = "string",
                format = "date-time",
                nullable = true
        )
        LocalDateTime updatedDate

) {
}

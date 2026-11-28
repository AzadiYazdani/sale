package com.haraji.business.api.image;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(
        name = "BusinessImageResponse",
        description = "اطلاعات تصویر ثبت‌شده برای کسب‌وکار یا شعبه"
)
public record BusinessImageResponse(

        @Schema(
                description = "شناسه تصویر",
                example = "25"
        )
        Long id,

        @Schema(
                description = "شناسه کسب‌وکار؛ در صورت تعلق تصویر به کسب‌وکار مقدار دارد",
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
                description = "شناسه شعبه؛ در صورت تعلق تصویر به شعبه مقدار دارد",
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
                description = "آدرس قابل دسترسی تصویر",
                example = "/api/files/business/images/25",
                nullable = false
        )
        String filePath,

        @Schema(
                description = "نام اصلی فایل هنگام بارگذاری",
                example = "store-front.jpg",
                nullable = true
        )
        String originalFileName,

        @Schema(
                description = "نوع محتوای فایل",
                example = "image/jpeg",
                nullable = true
        )
        String contentType,

        @Schema(
                description = "حجم فایل بر حسب بایت",
                example = "245760",
                nullable = true
        )
        Long fileSize,

        @Schema(
                description = "متن جایگزین تصویر",
                example = "نمای بیرونی فروشگاه",
                nullable = true
        )
        String altText,

        @Schema(
                description = "ترتیب نمایش تصویر",
                example = "0"
        )
        Integer displayOrder,

        @Schema(
                description = "آیا تصویر اصلی است؟",
                example = "true"
        )
        boolean primary,

        @Schema(
                description = "آیا تصویر فعال است؟",
                example = "true"
        )
        boolean active,

        @Schema(
                description = "تاریخ ثبت تصویر",
                example = "2025-03-21T12:30:00",
                type = "string",
                format = "date-time"
        )
        LocalDateTime createdDate,

        @Schema(
                description = "تاریخ آخرین ویرایش تصویر",
                example = "2025-03-22T10:00:00",
                type = "string",
                format = "date-time",
                nullable = true
        )
        LocalDateTime updatedDate

) {
}

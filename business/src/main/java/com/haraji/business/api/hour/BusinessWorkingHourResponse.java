package com.haraji.business.api.hour;

import com.haraji.business.constant.DayOfWeek;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Schema(description = "اطلاعات کامل یک بازه ساعت کاری")
public record BusinessWorkingHourResponse(

        @Schema(description = "شناسه بازه ساعت کاری", example = "20")
        Long id,

        @Schema(description = "شناسه کسب‌وکار؛ در صورت تعلق بازه به کسب‌وکار مقدار دارد", example = "10")
        Long businessId,

        @Schema(description = "شناسه شعبه؛ در صورت تعلق بازه به شعبه مقدار دارد", example = "5")
        Long branchId,

        @Schema(description = "روز هفته", example = "SATURDAY")
        DayOfWeek dayOfWeek,

        @Schema(description = "ساعت شروع فعالیت", example = "09:00")
        LocalTime startTime,

        @Schema(description = "ساعت پایان فعالیت", example = "17:00")
        LocalTime endTime,

        @Schema(description = "تعطیل بودن روز یا بازه", example = "false")
        boolean closed,

        @Schema(description = "تاریخ ایجاد", example = "2026-11-17T09:00:00")
        LocalDateTime createdDate,

        @Schema(description = "تاریخ آخرین ویرایش", example = "2026-11-17T10:00:00")
        LocalDateTime updatedDate

) {
}

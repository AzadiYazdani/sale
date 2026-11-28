package com.haraji.business.api.hour;

import com.haraji.business.constant.DayOfWeek;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

@Schema(description = "اطلاعات خلاصه یک بازه ساعت کاری")
public record BusinessWorkingHourSummaryResponse(

        @Schema(description = "شناسه بازه", example = "20")
        Long id,

        @Schema(description = "روز هفته", example = "SATURDAY")
        DayOfWeek dayOfWeek,

        @Schema(description = "ساعت شروع", example = "09:00")
        LocalTime startTime,

        @Schema(description = "ساعت پایان", example = "17:00")
        LocalTime endTime,

        @Schema(description = "تعطیل بودن روز یا بازه", example = "false")
        boolean closed

) {
}

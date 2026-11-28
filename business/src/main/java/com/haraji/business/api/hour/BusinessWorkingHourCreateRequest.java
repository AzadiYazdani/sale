package com.haraji.business.api.hour;

import com.haraji.business.constant.DayOfWeek;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

@Schema(description = "اطلاعات لازم برای ثبت یک بازه ساعت کاری")
public record BusinessWorkingHourCreateRequest(

        @NotNull(message = "انتخاب روز هفته الزامی است")
        @Schema(
                description = "روز هفته",
                example = "SATURDAY",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        DayOfWeek dayOfWeek,

        @Schema(
                description = "ساعت شروع فعالیت؛ در روز تعطیل باید خالی باشد",
                example = "09:00"
        )
        LocalTime startTime,

        @Schema(
                description = "ساعت پایان فعالیت؛ در روز تعطیل باید خالی باشد",
                example = "17:00"
        )
        LocalTime endTime,

        @Schema(
                description = "تعطیل بودن این بازه برای روز انتخاب‌شده",
                example = "false",
                defaultValue = "false"
        )
        Boolean closed

) {
}

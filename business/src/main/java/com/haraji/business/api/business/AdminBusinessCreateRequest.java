package com.haraji.business.api.business;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "اطلاعات ثبت کسب‌وکار توسط مدیر سامانه")
public record AdminBusinessCreateRequest(

        @Schema(
                description = "شناسه کاربری که مالک کسب‌وکار خواهد بود",
                example = "25",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull
        @Positive
        Long ownerUserId,

        @Schema(
                description = "اطلاعات کسب‌وکار و شعب آن",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull
        @Valid
        BusinessCreateRequest business

) {
}

package com.haraji.business.api.business;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BusinessRejectRequest(
        @NotBlank(message = "علت رد کسب‌وکار الزامی است")
        @Size(max = 1000, message = "علت رد نمی‌تواند بیشتر از ۱۰۰۰ کاراکتر باشد")
        String rejectionReason
) {
}

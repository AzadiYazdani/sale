package com.haraji.business.api.social;

import com.haraji.business.constant.BusinessSocialPlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BusinessSocialLinkCreateRequest(

        @NotNull
        BusinessSocialPlatform platform,

        @NotBlank
        @Size(max = 1000)
        String url,

        @Size(max = 100)
        String title

) {
}

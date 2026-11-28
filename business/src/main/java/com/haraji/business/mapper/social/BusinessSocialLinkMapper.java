package com.haraji.business.mapper.social;

import com.haraji.business.api.social.BusinessSocialLinkResponse;
import com.haraji.business.database.entity.social.BusinessSocialLinkEntity;
import com.haraji.business.dto.social.response.BusinessSocialLinkSummaryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BusinessSocialLinkMapper {

    @Mapping(target = "businessId", source = "business.id")
    @Mapping(target = "businessName", source = "business.name")
    BusinessSocialLinkResponse toResponse(BusinessSocialLinkEntity entity);

    BusinessSocialLinkSummaryResponse toSummaryResponse(BusinessSocialLinkEntity entity);
}

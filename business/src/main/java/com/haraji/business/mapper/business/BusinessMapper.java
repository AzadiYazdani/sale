package com.haraji.business.mapper.business;

import com.haraji.business.api.branch.BusinessBranchResponse;
import com.haraji.business.api.business.BusinessResponse;
import com.haraji.business.api.business.BusinessSummaryResponse;
import com.haraji.business.api.social.BusinessSocialLinkResponse;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.database.entity.social.BusinessSocialLinkEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BusinessMapper {

    @Mapping(target = "activityTypeId", source = "activityType.id")
    @Mapping(target = "activityTypeTitle", source = "activityType.title")
    @Mapping(target = "cityId", source = "city.id")
    @Mapping(target = "cityName", source = "city.name")
    @Mapping(target = "provinceId", source = "city.province.id")
    @Mapping(target = "provinceName", source = "city.province.name")
    BusinessResponse toResponse(BusinessEntity entity);

    @Mapping(target = "activityTypeId", source = "activityType.id")
    @Mapping(target = "activityTypeTitle", source = "activityType.title")
    @Mapping(target = "cityId", source = "city.id")
    @Mapping(target = "cityName", source = "city.name")
    BusinessSummaryResponse toSummaryResponse(BusinessEntity entity);

    @Mapping(target = "cityId", source = "city.id")
    @Mapping(target = "cityName", source = "city.name")
    @Mapping(target = "provinceId", source = "city.province.id")
    @Mapping(target = "provinceName", source = "city.province.name")
    BusinessBranchResponse toBranchResponse(BusinessBranchEntity entity);

    BusinessSocialLinkResponse toSocialLinkResponse(BusinessSocialLinkEntity entity);
}

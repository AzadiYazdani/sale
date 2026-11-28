package com.haraji.business.mapper.branch;

import com.haraji.business.api.branch.BusinessBranchResponse;
import com.haraji.business.api.branch.BusinessBranchSummaryResponse;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BusinessBranchMapper {

    @Mapping(target = "businessId", source = "business.id")
    @Mapping(target = "businessName", source = "business.name")
    @Mapping(target = "cityId", source = "city.id")
    @Mapping(target = "cityName", source = "city.name")
    @Mapping(target = "provinceId", source = "city.province.id")
    @Mapping(target = "provinceName", source = "city.province.name")
    BusinessBranchResponse toResponse(BusinessBranchEntity entity);

    @Mapping(target = "businessId", source = "business.id")
    @Mapping(target = "cityId", source = "city.id")
    @Mapping(target = "cityName", source = "city.name")
    BusinessBranchSummaryResponse toSummaryResponse(BusinessBranchEntity entity);
}

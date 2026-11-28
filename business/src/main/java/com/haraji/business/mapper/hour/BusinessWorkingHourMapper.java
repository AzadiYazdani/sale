package com.haraji.business.mapper.hour;

import com.haraji.business.api.hour.BusinessWorkingHourResponse;
import com.haraji.business.api.hour.BusinessWorkingHourSummaryResponse;
import com.haraji.business.database.entity.business.BusinessWorkingHourEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BusinessWorkingHourMapper {

    @Mapping(target = "businessId", source = "business.id")
    @Mapping(target = "branchId", source = "branch.id")
    BusinessWorkingHourResponse toResponse(BusinessWorkingHourEntity entity);

    BusinessWorkingHourSummaryResponse toSummaryResponse(BusinessWorkingHourEntity entity);
}

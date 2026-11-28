
package com.haraji.business.mapper.image;

import com.haraji.business.api.image.BusinessImageResponse;
import com.haraji.business.database.entity.image.BusinessImageEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BusinessImageMapper {

    @Mapping(target = "businessId", source = "business.id")
    @Mapping(target = "businessName", source = "business.name")
    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")
    BusinessImageResponse toResponse(BusinessImageEntity image);
}


package com.haraji.business.mapper.license;

import com.haraji.business.api.license.BusinessLicenseResponse;
import com.haraji.business.database.entity.business.BusinessLicenseEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BusinessLicenseMapper {

    @Mapping(target = "businessId", source = "business.id")
    @Mapping(target = "businessName", source = "business.name")
    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")
    @Mapping(target = "businessUnionId", source = "businessUnion.id")
    @Mapping(target = "businessUnionTitle", source = "businessUnion.title")
    @Mapping(target = "businessCategoryId", source = "businessCategory.id")
    @Mapping(target = "businessCategoryTitle", source = "businessCategory.title")
    BusinessLicenseResponse toResponse(BusinessLicenseEntity license);
}

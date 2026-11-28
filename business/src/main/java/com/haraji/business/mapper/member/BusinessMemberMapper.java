package com.haraji.business.mapper.member;

import com.haraji.business.api.member.BusinessMemberResponse;
import com.haraji.business.api.member.BusinessMemberSummaryResponse;
import com.haraji.business.database.entity.member.BusinessMemberEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BusinessMemberMapper {

    @Mapping(target = "businessId", source = "business.id")
    @Mapping(target = "businessName", source = "business.name")
    BusinessMemberResponse toResponse(BusinessMemberEntity entity);

    BusinessMemberSummaryResponse toSummaryResponse(BusinessMemberEntity entity);
}


package com.haraji.business.database.repository.business;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.constant.BusinessType;
import com.haraji.business.constant.BusinessVerificationStatus;
import com.haraji.business.database.entity.business.BusinessEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessRepository extends JpaRepository<BusinessEntity, Long> {

    Optional<BusinessEntity> findByIdAndMembers_UserIdAndMembers_RoleAndMembers_Status(
            Long businessId,
            Long userId,
            BusinessMemberRole role,
            BusinessMemberStatus status
    );

    Page<BusinessEntity> findAllByMembers_UserIdAndMembers_RoleAndMembers_Status(
            Long userId,
            BusinessMemberRole role,
            BusinessMemberStatus status,
            Pageable pageable
    );

    Page<BusinessEntity> findAllByVerificationStatus(
            BusinessVerificationStatus verificationStatus,
            Pageable pageable
    );

    Page<BusinessEntity> findAllByBusinessType(
            BusinessType businessType,
            Pageable pageable
    );

    Page<BusinessEntity> findAllByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

}

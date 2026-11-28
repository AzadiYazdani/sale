
package com.haraji.business.database.repository.member;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.database.entity.member.BusinessMemberEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessMemberRepository extends JpaRepository<BusinessMemberEntity, Long> {

    Optional<BusinessMemberEntity> findByIdAndBusiness_Id(
            Long memberId,
            Long businessId
    );

    Optional<BusinessMemberEntity> findByBusiness_IdAndUserId(
            Long businessId,
            Long userId
    );

    boolean existsByBusiness_IdAndUserId(Long businessId, Long userId);

    List<BusinessMemberEntity> findAllByBusiness_IdOrderByIdAsc(Long businessId);

    Page<BusinessMemberEntity> findAllByBusiness_Id(
            Long businessId,
            Pageable pageable
    );

    List<BusinessMemberEntity> findAllByBusiness_IdAndStatusOrderByIdAsc(
            Long businessId,
            BusinessMemberStatus status
    );

    Page<BusinessMemberEntity> findAllByBusiness_IdAndStatus(
            Long businessId,
            BusinessMemberStatus status,
            Pageable pageable
    );

    Page<BusinessMemberEntity> findAllByBusiness_IdAndRole(
            Long businessId,
            BusinessMemberRole role,
            Pageable pageable
    );

    List<BusinessMemberEntity> findAllByUserIdAndStatusOrderByIdAsc(
            Long userId,
            BusinessMemberStatus status
    );

    boolean existsByBusiness_IdAndUserIdAndStatus(
            Long businessId,
            Long userId,
            BusinessMemberStatus status
    );

    long countByBusiness_IdAndStatus(
            Long businessId,
            BusinessMemberStatus status
    );

    long countByBusiness_IdAndRoleAndStatus(
            Long businessId,
            BusinessMemberRole role,
            BusinessMemberStatus status
    );
}

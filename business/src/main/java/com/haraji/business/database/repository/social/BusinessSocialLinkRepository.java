
package com.haraji.business.database.repository.social;

import com.haraji.business.constant.BusinessSocialPlatform;
import com.haraji.business.database.entity.social.BusinessSocialLinkEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessSocialLinkRepository extends JpaRepository<BusinessSocialLinkEntity, Long> {

    Optional<BusinessSocialLinkEntity> findByIdAndBusiness_Id(
            Long linkId,
            Long businessId
    );

    List<BusinessSocialLinkEntity> findAllByBusiness_IdOrderByDisplayOrderAscIdAsc(
            Long businessId
    );

    List<BusinessSocialLinkEntity> findAllByBusiness_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            Long businessId
    );

    Page<BusinessSocialLinkEntity> findAllByBusiness_Id(
            Long businessId,
            Pageable pageable
    );

    List<BusinessSocialLinkEntity> findAllByBusiness_IdAndPlatform(
            Long businessId,
            BusinessSocialPlatform platform
    );

    Optional<BusinessSocialLinkEntity> findByBusiness_IdAndPlatformAndActiveTrue(
            Long businessId,
            BusinessSocialPlatform platform
    );

    boolean existsByBusiness_IdAndPlatformAndActiveTrue(
            Long businessId,
            BusinessSocialPlatform platform
    );

    long countByBusiness_IdAndActiveTrue(Long businessId);
}


package com.haraji.business.database.repository.image;

import com.haraji.business.database.entity.image.BusinessImageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessImageRepository extends JpaRepository<BusinessImageEntity, Long> {

    Optional<BusinessImageEntity> findByIdAndBusiness_Id(
            Long imageId,
            Long businessId
    );

    Optional<BusinessImageEntity> findByIdAndBranch_Id(
            Long imageId,
            Long branchId
    );

    List<BusinessImageEntity> findAllByBusiness_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            Long businessId
    );

    List<BusinessImageEntity> findAllByBranch_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            Long branchId
    );

    Page<BusinessImageEntity> findAllByBusiness_Id(
            Long businessId,
            Pageable pageable
    );

    Page<BusinessImageEntity> findAllByBranch_Id(
            Long branchId,
            Pageable pageable
    );

    Optional<BusinessImageEntity> findByBusiness_IdAndPrimaryTrueAndActiveTrue(
            Long businessId
    );

    Optional<BusinessImageEntity> findByBranch_IdAndPrimaryTrueAndActiveTrue(
            Long branchId
    );

    long countByBusiness_IdAndActiveTrue(Long businessId);

    long countByBranch_IdAndActiveTrue(Long branchId);
}

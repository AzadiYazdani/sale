
package com.haraji.business.database.repository.business;

import com.haraji.business.constant.BusinessVerificationStatus;
import com.haraji.business.database.entity.business.BusinessLicenseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessLicenseRepository extends JpaRepository<BusinessLicenseEntity, Long> {

    Optional<BusinessLicenseEntity> findByIdAndBusiness_Id(Long id, Long businessId);

    Optional<BusinessLicenseEntity> findByIdAndBranch_Id(Long id, Long branchId);

    List<BusinessLicenseEntity> findAllByBusiness_IdOrderByIdDesc(Long businessId);

    List<BusinessLicenseEntity> findAllByBranch_IdOrderByIdDesc(Long branchId);

    Optional<BusinessLicenseEntity> findByBusiness_IdAndCurrentTrue(Long businessId);

    Optional<BusinessLicenseEntity> findByBranch_IdAndCurrentTrue(Long branchId);

    Page<BusinessLicenseEntity> findAllByBusiness_Id(Long businessId, Pageable pageable);

    Page<BusinessLicenseEntity> findAllByBranch_Id(Long branchId, Pageable pageable);

    Page<BusinessLicenseEntity> findAllByVerificationStatus(
            BusinessVerificationStatus verificationStatus,
            Pageable pageable
    );

    Page<BusinessLicenseEntity> findAllByBusiness_IdAndVerificationStatus(
            Long businessId,
            BusinessVerificationStatus verificationStatus,
            Pageable pageable
    );

    Page<BusinessLicenseEntity> findAllByBranch_IdAndVerificationStatus(
            Long branchId,
            BusinessVerificationStatus verificationStatus,
            Pageable pageable
    );

    boolean existsByBusiness_IdAndCurrentTrue(Long businessId);

    boolean existsByBranch_IdAndCurrentTrue(Long branchId);

    boolean existsByLicenseNumber(String licenseNumber);
}

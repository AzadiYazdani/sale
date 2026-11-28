
package com.haraji.business.database.repository.branch;

import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessBranchRepository extends JpaRepository<BusinessBranchEntity, Long> {

    Optional<BusinessBranchEntity> findByIdAndBusiness_Id(Long id, Long businessId);

    List<BusinessBranchEntity> findAllByBusiness_IdOrderByIdAsc(Long businessId);

    Page<BusinessBranchEntity> findAllByBusiness_IdAndActive(
            Long businessId,
            boolean active,
            Pageable pageable
    );

    long countByBusiness_IdAndActive(Long businessId, boolean active);
}

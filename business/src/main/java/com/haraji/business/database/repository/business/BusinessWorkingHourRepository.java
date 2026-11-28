
package com.haraji.business.database.repository.business;

import com.haraji.business.constant.DayOfWeek;
import com.haraji.business.database.entity.business.BusinessWorkingHourEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessWorkingHourRepository extends JpaRepository<BusinessWorkingHourEntity, Long> {

    Optional<BusinessWorkingHourEntity> findByIdAndBusiness_Id(
            Long workingHourId,
            Long businessId
    );

    Optional<BusinessWorkingHourEntity> findByIdAndBranch_Id(
            Long workingHourId,
            Long branchId
    );

    List<BusinessWorkingHourEntity> findAllByBusiness_Id(Long businessId);

    List<BusinessWorkingHourEntity> findAllByBranch_Id(Long branchId);

    List<BusinessWorkingHourEntity> findAllByBusiness_IdAndDayOfWeek(
            Long businessId,
            DayOfWeek dayOfWeek
    );

    List<BusinessWorkingHourEntity> findAllByBranch_IdAndDayOfWeek(
            Long branchId,
            DayOfWeek dayOfWeek
    );

    boolean existsByBusiness_IdAndDayOfWeek(
            Long businessId,
            DayOfWeek dayOfWeek
    );

    boolean existsByBranch_IdAndDayOfWeek(
            Long branchId,
            DayOfWeek dayOfWeek
    );

    long countByBusiness_Id(Long businessId);

    long countByBranch_Id(Long branchId);

    void deleteAllByBusiness_Id(Long businessId);

    void deleteAllByBranch_Id(Long branchId);
}

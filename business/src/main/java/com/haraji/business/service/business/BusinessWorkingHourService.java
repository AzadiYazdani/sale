
package com.haraji.business.service.business;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.constant.BusinessType;
import com.haraji.business.constant.DayOfWeek;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.database.entity.business.BusinessWorkingHourEntity;
import com.haraji.business.database.repository.branch.BusinessBranchRepository;
import com.haraji.business.database.repository.business.BusinessRepository;
import com.haraji.business.database.repository.business.BusinessWorkingHourRepository;
import com.haraji.common.constant.EntityType;
import com.haraji.common.exception.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class BusinessWorkingHourService {

    private final BusinessWorkingHourRepository workingHourRepository;
    private final BusinessRepository businessRepository;
    private final BusinessBranchRepository branchRepository;

    public BusinessWorkingHourService(
            BusinessWorkingHourRepository workingHourRepository,
            BusinessRepository businessRepository,
            BusinessBranchRepository branchRepository
    ) {
        this.workingHourRepository = workingHourRepository;
        this.businessRepository = businessRepository;
        this.branchRepository = branchRepository;
    }

    public BusinessWorkingHourEntity createForBusiness(
            Long businessId,
            Long userId,
            BusinessWorkingHourEntity workingHour
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateWorkingHour(workingHour);

        validateNoOverlapForBusiness(
                businessId,
                workingHour,
                null
        );

        workingHour.setId(null);
        workingHour.setBusiness(business);
        workingHour.setBranch(null);

        business.addWorkingHour(workingHour);

        return workingHourRepository.save(workingHour);
    }

    public BusinessWorkingHourEntity createForBranch(
            Long businessId,
            Long branchId,
            Long userId,
            BusinessWorkingHourEntity workingHour
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        BusinessBranchEntity branch = getBranch(businessId, branchId);

        validateWorkingHour(workingHour);

        validateNoOverlapForBranch(
                branchId,
                workingHour,
                null
        );

        workingHour.setId(null);
        workingHour.setBusiness(null);
        workingHour.setBranch(branch);

        branch.addWorkingHour(workingHour);

        return workingHourRepository.save(workingHour);
    }

    public BusinessWorkingHourEntity updateForBusiness(
            Long businessId,
            Long workingHourId,
            Long userId,
            BusinessWorkingHourEntity updatedWorkingHour
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessWorkingHourEntity workingHour =
                getBusinessWorkingHour(businessId, workingHourId);

        validateWorkingHour(updatedWorkingHour);

        validateNoOverlapForBusiness(
                businessId,
                updatedWorkingHour,
                workingHourId
        );

        copyWorkingHour(updatedWorkingHour, workingHour);

        return workingHourRepository.save(workingHour);
    }

    public BusinessWorkingHourEntity updateForBranch(
            Long businessId,
            Long branchId,
            Long workingHourId,
            Long userId,
            BusinessWorkingHourEntity updatedWorkingHour
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        BusinessWorkingHourEntity workingHour =
                getBranchWorkingHour(branchId, workingHourId);

        validateWorkingHour(updatedWorkingHour);

        validateNoOverlapForBranch(
                branchId,
                updatedWorkingHour,
                workingHourId
        );

        copyWorkingHour(updatedWorkingHour, workingHour);

        return workingHourRepository.save(workingHour);
    }

    public void deleteForBusiness(
            Long businessId,
            Long workingHourId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessWorkingHourEntity workingHour =
                getBusinessWorkingHour(businessId, workingHourId);

        workingHourRepository.delete(workingHour);
    }

    public void deleteForBranch(
            Long businessId,
            Long branchId,
            Long workingHourId,
            Long userId
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        BusinessWorkingHourEntity workingHour =
                getBranchWorkingHour(branchId, workingHourId);

        workingHourRepository.delete(workingHour);
    }

    @Transactional(readOnly = true)
    public BusinessWorkingHourEntity getByBusiness(
            Long businessId,
            Long workingHourId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return getBusinessWorkingHour(businessId, workingHourId);
    }

    @Transactional(readOnly = true)
    public BusinessWorkingHourEntity getByBranch(
            Long businessId,
            Long branchId,
            Long workingHourId,
            Long userId
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        return getBranchWorkingHour(branchId, workingHourId);
    }

    @Transactional(readOnly = true)
    public List<BusinessWorkingHourEntity> getAllByBusiness(
            Long businessId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return sortWorkingHours(
                workingHourRepository.findAllByBusiness_Id(businessId)
        );
    }

    @Transactional(readOnly = true)
    public List<BusinessWorkingHourEntity> getAllByBranch(
            Long businessId,
            Long branchId,
            Long userId
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        return sortWorkingHours(
                workingHourRepository.findAllByBranch_Id(branchId)
        );
    }

    @Transactional(readOnly = true)
    public List<BusinessWorkingHourEntity> getByBusinessAndDay(
            Long businessId,
            Long userId,
            DayOfWeek dayOfWeek
    ) {
        getOwnedBusiness(businessId, userId);

        validateDayOfWeek(dayOfWeek);

        return sortWorkingHours(
                workingHourRepository.findAllByBusiness_IdAndDayOfWeek(
                        businessId,
                        dayOfWeek
                )
        );
    }

    @Transactional(readOnly = true)
    public List<BusinessWorkingHourEntity> getByBranchAndDay(
            Long businessId,
            Long branchId,
            Long userId,
            DayOfWeek dayOfWeek
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateMultiBranchBusiness(business);

        getBranch(businessId, branchId);

        validateDayOfWeek(dayOfWeek);

        return sortWorkingHours(
                workingHourRepository.findAllByBranch_IdAndDayOfWeek(
                        branchId,
                        dayOfWeek
                )
        );
    }

    private void validateWorkingHour(BusinessWorkingHourEntity workingHour) {
        if (workingHour == null) {
            throw new IllegalArgumentException(
                    "Working hour information is required"
            );
        }

        validateDayOfWeek(workingHour.getDayOfWeek());

        if (workingHour.isClosed()) {
            if (workingHour.getStartTime() != null
                    || workingHour.getEndTime() != null) {
                throw new IllegalArgumentException(
                        "Closed days cannot have start or end time"
                );
            }

            return;
        }

        LocalTime startTime = workingHour.getStartTime();
        LocalTime endTime = workingHour.getEndTime();

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Start and end times are required for open days"
            );
        }

        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException(
                    "Start time must be before end time"
            );
        }
    }

    private void validateNoOverlapForBusiness(
            Long businessId,
            BusinessWorkingHourEntity newWorkingHour,
            Long excludedId
    ) {
        List<BusinessWorkingHourEntity> existingHours =
                workingHourRepository.findAllByBusiness_IdAndDayOfWeek(
                        businessId,
                        newWorkingHour.getDayOfWeek()
                );

        validateNoOverlap(existingHours, newWorkingHour, excludedId);
    }

    private void validateNoOverlapForBranch(
            Long branchId,
            BusinessWorkingHourEntity newWorkingHour,
            Long excludedId
    ) {
        List<BusinessWorkingHourEntity> existingHours =
                workingHourRepository.findAllByBranch_IdAndDayOfWeek(
                        branchId,
                        newWorkingHour.getDayOfWeek()
                );

        validateNoOverlap(existingHours, newWorkingHour, excludedId);
    }

    private void validateNoOverlap(
            List<BusinessWorkingHourEntity> existingHours,
            BusinessWorkingHourEntity newWorkingHour,
            Long excludedId
    ) {
        for (BusinessWorkingHourEntity existing : existingHours) {

            if (excludedId != null && existing.getId().equals(excludedId)) {
                continue;
            }

            if (newWorkingHour.isClosed() || existing.isClosed()) {
                throw new IllegalStateException(
                        "A closed day cannot have other working intervals"
                );
            }

            boolean overlaps =
                    newWorkingHour.getStartTime().isBefore(existing.getEndTime())
                    && existing.getStartTime().isBefore(newWorkingHour.getEndTime());

            if (overlaps) {
                throw new IllegalStateException(
                        "Working hour intervals cannot overlap"
                );
            }
        }
    }

    private void copyWorkingHour(
            BusinessWorkingHourEntity source,
            BusinessWorkingHourEntity target
    ) {
        target.setDayOfWeek(source.getDayOfWeek());
        target.setStartTime(source.getStartTime());
        target.setEndTime(source.getEndTime());
        target.setClosed(source.isClosed());
    }

    private List<BusinessWorkingHourEntity> sortWorkingHours(
            List<BusinessWorkingHourEntity> workingHours
    ) {
        return workingHours.stream()
                .sorted(
                        Comparator
                                .comparingInt(
                                        (BusinessWorkingHourEntity hour) ->
                                                hour.getDayOfWeek().ordinal()
                                )
                                .thenComparing(
                                        BusinessWorkingHourEntity::getStartTime,
                                        Comparator.nullsLast(Comparator.naturalOrder())
                                )
                )
                .toList();
    }

    private void validateDayOfWeek(DayOfWeek dayOfWeek) {
        if (dayOfWeek == null) {
            throw new IllegalArgumentException("Day of week is required");
        }
    }

    private BusinessEntity getOwnedBusiness(Long businessId, Long userId) {
        return businessRepository
                .findByIdAndMembers_UserIdAndMembers_RoleAndMembers_Status(
                        businessId,
                        userId,
                        BusinessMemberRole.OWNER,
                        BusinessMemberStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(EntityType.BUSINESS, businessId)
                );
    }

    private BusinessBranchEntity getBranch(Long businessId, Long branchId) {
        return branchRepository.findByIdAndBusiness_Id(branchId, businessId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.BUSINESS_BRANCH, branchId));
    }

    private BusinessWorkingHourEntity getBusinessWorkingHour(
            Long businessId,
            Long workingHourId
    ) {
        return workingHourRepository.findByIdAndBusiness_Id(
                        workingHourId,
                        businessId
                )
                .orElseThrow(
                        () -> new EntityNotFoundException(EntityType.BUSINESS, businessId)
                );
    }

    private BusinessWorkingHourEntity getBranchWorkingHour(
            Long branchId,
            Long workingHourId
    ) {
        return workingHourRepository.findByIdAndBranch_Id(
                        workingHourId,
                        branchId
                )
                .orElseThrow(
                        () -> new EntityNotFoundException(EntityType.BUSINESS_BRANCH, branchId)
                );
    }

    private void validateMultiBranchBusiness(BusinessEntity business) {
        if (business.getBusinessType() != BusinessType.MULTI) {
            throw new IllegalStateException(
                    "Branch working hours are only allowed for multi-branch businesses"
            );
        }
    }
}

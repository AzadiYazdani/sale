
package com.haraji.business.database.entity.business;

import com.haraji.baseinfo.database.entity.BaseEntity;
import com.haraji.baseinfo.database.entity.business.ActivityTypeEntity;
import com.haraji.baseinfo.database.entity.location.CityEntity;
import com.haraji.business.constant.BusinessType;
import com.haraji.business.constant.BusinessVerificationStatus;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import com.haraji.business.database.entity.image.BusinessImageEntity;
import com.haraji.business.database.entity.member.BusinessMemberEntity;
import com.haraji.business.database.entity.social.BusinessSocialLinkEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(
        schema = "sale_db",
        name = "biz_business"
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(setterPrefix = "set", toBuilder = true)
public class BusinessEntity extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "business_type",
            nullable = false,
            length = 20
    )
    private BusinessType businessType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "activity_type_id",
            nullable = false
    )
    private ActivityTypeEntity activityType;

    @OneToMany(
            mappedBy = "business",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            }
    )
    @OrderBy("id DESC")
    @Builder.Default
    private List<BusinessLicenseEntity> licenses = new ArrayList<>();

    @Column(name = "reviewed_by_user_id")
    private Long reviewedByUserId;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    /*
     * اطلاعات مکانی کسب‌وکارهای SINGLE
     * برای ONLINE و MULTI این فیلدها می‌توانند null باشند.
     */

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id")
    private CityEntity city;

    @Column(length = 1000)
    private String address;

    @Column(name = "postal_code", length = 10)
    private String postalCode;

    /*
     * اطلاعات تماس عمومی کسب‌وکار
     */

    @Column(length = 30)
    private String telephone;

    @Column(length = 30)
    private String mobile;

    @Column(
            precision = 10,
            scale = 7
    )
    private BigDecimal latitude;

    @Column(
            precision = 10,
            scale = 7
    )
    private BigDecimal longitude;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "verification_status",
            nullable = false,
            length = 30
    )
    @Builder.Default
    private BusinessVerificationStatus verificationStatus =
            BusinessVerificationStatus.UNVERIFIED;

    @Column(name = "created_by_user_id", nullable = false)
    private Long createdByUserId;

    @OneToMany(
            mappedBy = "business",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            }
    )
    @OrderBy("id ASC")
    @Builder.Default
    private List<BusinessBranchEntity> branches = new ArrayList<>();

    @OneToMany(
            mappedBy = "business",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            }
    )
    @Builder.Default
    private List<BusinessImageEntity> images = new ArrayList<>();

    @OneToMany(
            mappedBy = "business",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            }
    )
    @Builder.Default
    private List<BusinessSocialLinkEntity> socialLinks = new ArrayList<>();

    @OneToMany(
            mappedBy = "business",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            }
    )
    @Builder.Default
    private List<BusinessMemberEntity> members = new ArrayList<>();

    @OrderBy("id ASC")
    @Builder.Default
    @OneToMany(
            mappedBy = "business",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            }
    )
    private List<BusinessWorkingHourEntity> workingHours = new ArrayList<>();

    public void addLicense(BusinessLicenseEntity license) {
        if (license == null || licenses.contains(license)) {
            return;
        }

        if (license.getBusiness() != null
                && !Objects.equals(license.getBusiness().getId(), getId())) {
            throw new IllegalArgumentException(
                    "License already belongs to another business"
            );
        }

        if (license.getBranch() != null) {
            throw new IllegalArgumentException(
                    "License already belongs to a branch"
            );
        }

        licenses.add(license);
        license.setBranch(null);
        license.setBusiness(this);
    }

    public void addBranch(BusinessBranchEntity branch) {
        if (branch == null || branches.contains(branch)) {
            return;
        }

        if (branch.getBusiness() != null
                && !Objects.equals(branch.getBusiness().getId(), getId())) {
            throw new IllegalArgumentException(
                    "Branch already belongs to another business"
            );
        }

        branches.add(branch);
        branch.setBusiness(this);
    }

    public void deactivateBranch(BusinessBranchEntity branch) {
        if (branch == null || !branches.contains(branch)) {
            return;
        }

        branch.deactivate();
    }

    public void addImage(BusinessImageEntity image) {
        if (image == null || images.contains(image)) {
            return;
        }

        if (image.getBranch() != null) {
            throw new IllegalArgumentException(
                    "Image already belongs to a branch"
            );
        }

        if (image.getBusiness() != null
                && !Objects.equals(image.getBusiness().getId(), getId())) {
            throw new IllegalArgumentException(
                    "Image already belongs to another business"
            );
        }

        images.add(image);
        image.setBusiness(this);
        image.setBranch(null);
    }

    public void addSocialLink(BusinessSocialLinkEntity socialLink) {
        if (socialLink == null || socialLinks.contains(socialLink)) {
            return;
        }

        if (socialLink.getBusiness() != null
                && !Objects.equals(socialLink.getBusiness().getId(), getId())) {
            throw new IllegalArgumentException(
                    "Social link already belongs to another business"
            );
        }

        socialLinks.add(socialLink);
        socialLink.setBusiness(this);
    }

    public void addMember(BusinessMemberEntity member) {
        if (member == null || members.contains(member)) {
            return;
        }

        if (member.getBusiness() != null
                && !Objects.equals(member.getBusiness().getId(), getId())) {
            throw new IllegalArgumentException(
                    "Member already belongs to another business"
            );
        }

        members.add(member);
        member.setBusiness(this);
    }

    public void addWorkingHour(BusinessWorkingHourEntity workingHour) {
        if (workingHour == null || workingHours.contains(workingHour)) {
            return;
        }

        if (workingHour.getBranch() != null) {
            throw new IllegalArgumentException(
                    "Working hour already belongs to a branch"
            );
        }

        if (workingHour.getBusiness() != null
                && !Objects.equals(workingHour.getBusiness().getId(), getId())) {
            throw new IllegalArgumentException(
                    "Working hour already belongs to another business"
            );
        }

        workingHours.add(workingHour);
        workingHour.setBranch(null);
        workingHour.setBusiness(this);
    }
}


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
import java.util.ArrayList;
import java.util.List;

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
     * برای هر سه نوع کسب‌وکار قابل استفاده است.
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
    private List<BusinessSocialLinkEntity> socialLinks =
            new ArrayList<>();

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

        licenses.add(license);
        license.setBranch(null);
        license.setBusiness(this);
    }

    public void addBranch(BusinessBranchEntity branch) {
        if (branch == null || branches.contains(branch)) {
            return;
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

        images.add(image);
        image.setBusiness(this);
        image.setBranch(null);
    }

    public void addSocialLink(BusinessSocialLinkEntity socialLink) {
        if (socialLink == null || socialLinks.contains(socialLink)) {
            return;
        }

        socialLinks.add(socialLink);
        socialLink.setBusiness(this);
    }

    public void addMember(BusinessMemberEntity member) {
        if (member == null || members.contains(member)) {
            return;
        }

        members.add(member);
        member.setBusiness(this);
    }

    public void addWorkingHour(BusinessWorkingHourEntity workingHour) {
        if (workingHour == null || workingHours.contains(workingHour)) {
            return;
        }

        workingHours.add(workingHour);
        workingHour.setBranch(null);
        workingHour.setBusiness(this);
    }
}

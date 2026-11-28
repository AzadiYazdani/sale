
package com.haraji.business.database.entity.branch;

import com.haraji.baseinfo.database.entity.BaseEntity;
import com.haraji.baseinfo.database.entity.location.CityEntity;
import com.haraji.business.constant.BusinessVerificationStatus;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.database.entity.business.BusinessLicenseEntity;
import com.haraji.business.database.entity.business.BusinessWorkingHourEntity;
import com.haraji.business.database.entity.image.BusinessImageEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(
        schema = "sale_db",
        name = "biz_business_branch",
        indexes = {
                @Index(name = "idx_biz_branch_business", columnList = "business_id"),
                @Index(name = "idx_biz_branch_city", columnList = "city_id"),
                @Index(name = "idx_biz_branch_active", columnList = "active")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(setterPrefix = "set", toBuilder = true)
public class BusinessBranchEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "business_id",
            nullable = false
    )
    private BusinessEntity business;

    @Column(nullable = false, length = 150)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "city_id",
            nullable = false
    )
    private CityEntity city;

    @Column(nullable = false, length = 1000)
    private String address;

    @Column(name = "postal_code", length = 10)
    private String postalCode;

    @Column(length = 30)
    private String telephone;

    @Column(length = 30)
    private String mobile;

    @Column(name = "manager_name", length = 150)
    private String managerName;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "verification_status",
            nullable = false,
            length = 30
    )
    @Builder.Default
    private BusinessVerificationStatus verificationStatus =
            BusinessVerificationStatus.UNVERIFIED;

    @OneToMany(
            mappedBy = "branch",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            }
    )
    @OrderBy("id DESC")
    @Builder.Default
    private List<BusinessLicenseEntity> licenses = new ArrayList<>();

    @OneToMany(
            mappedBy = "branch",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            }
    )
    @OrderBy("id ASC")
    @Builder.Default
    private List<BusinessWorkingHourEntity> workingHours =
            new ArrayList<>();

    @OneToMany(
            mappedBy = "branch",
            fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            }
    )
    @Builder.Default
    private List<BusinessImageEntity> images = new ArrayList<>();

    public void addLicense(BusinessLicenseEntity license) {
        if (license == null || licenses.contains(license)) {
            return;
        }

        licenses.add(license);
        license.setBusiness(null);
        license.setBranch(this);
    }

    public void addWorkingHour(BusinessWorkingHourEntity workingHour) {
        if (workingHour == null || workingHours.contains(workingHour)) {
            return;
        }

        workingHours.add(workingHour);
        workingHour.setBusiness(null);
        workingHour.setBranch(this);
    }

    public void addImage(BusinessImageEntity image) {
        if (image == null || images.contains(image)) {
            return;
        }

        if (image.getBusiness() != null) {
            throw new IllegalArgumentException(
                    "Image already belongs to a business"
            );
        }

        if (image.getBranch() != null
                && !Objects.equals(image.getBranch().getId(), getId())) {
            throw new IllegalArgumentException(
                    "Image already belongs to another branch"
            );
        }

        images.add(image);
        image.setBranch(this);
        image.setBusiness(null);
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }
}

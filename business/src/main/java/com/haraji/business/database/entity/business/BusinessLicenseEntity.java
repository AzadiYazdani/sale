
package com.haraji.business.database.entity.business;

import com.haraji.baseinfo.database.entity.BaseEntity;
import com.haraji.baseinfo.database.entity.business.BusinessCategoryEntity;
import com.haraji.baseinfo.database.entity.business.BusinessUnionEntity;
import com.haraji.business.constant.BusinessVerificationStatus;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Check;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        schema = "sale_db",
        name = "biz_business_license",
        indexes = {
                @Index(
                        name = "idx_business_license_business",
                        columnList = "business_id"
                ),
                @Index(
                        name = "idx_business_license_branch",
                        columnList = "branch_id"
                ),
                @Index(
                        name = "idx_business_license_number",
                        columnList = "license_number"
                )
        }
)
@Check(
        constraints = """
                (business_id IS NOT NULL AND branch_id IS NULL)
                OR
                (business_id IS NULL AND branch_id IS NOT NULL)
                """
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(setterPrefix = "set", toBuilder = true)
public class BusinessLicenseEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id")
    private BusinessEntity business;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private BusinessBranchEntity branch;

    @Column(name = "license_number", length = 100)
    private String licenseNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_union_id")
    private BusinessUnionEntity businessUnion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_category_id")
    private BusinessCategoryEntity businessCategory;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "document_path", length = 500)
    private String documentPath;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "verification_status",
            nullable = false,
            length = 30
    )
    @Builder.Default
    private BusinessVerificationStatus verificationStatus =
            BusinessVerificationStatus.UNVERIFIED;

    @Column(name = "is_current", nullable = false)
    @Builder.Default
    private boolean current = true;

    @Column(name = "reviewed_by_user_id")
    private Long reviewedByUserId;

    @Column(name = "reviewed_date")
    private LocalDateTime reviewedDate;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;


}
